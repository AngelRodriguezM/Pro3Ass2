package dk.via.pro3.station.outbox;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import java.util.NoSuchElementException;

/**
 * Store-and-forward: periodically delivers pending registrations to the central server.
 *
 * Delivery rules (they make retries safe, so every message is sent at least once):
 *  - 2xx               : delivered
 *  - 409 Conflict      : the server already has it (an earlier attempt got through), so delivered
 *  - 400 Bad Request   : the server will never accept it, marked FAILED for a person to fix
 *  - 404 / 5xx / other : try again next round, e.g. the animal from station 1 has not arrived yet
 *  - no connection     : stop this round, the network or server is down
 */
@Component
public class OutboxForwarder
{
  private static final Logger log = LoggerFactory.getLogger(OutboxForwarder.class);

  private final OutboxRepository repository;
  private final OutboxPayloadFactory payloadFactory;
  private final CentralClient centralClient;

  public OutboxForwarder(OutboxRepository repository, OutboxPayloadFactory payloadFactory,
      CentralClient centralClient)
  {
    this.repository = repository;
    this.payloadFactory = payloadFactory;
    this.centralClient = centralClient;
  }

  @Scheduled(fixedDelayString = "${station.sync-interval-ms:5000}",
      initialDelayString = "${station.sync-initial-delay-ms:5000}")
  public void scheduledForward()
  {
    int sent = forwardPending();
    if (sent > 0)
    {
      log.info("Delivered {} registration(s) to the central server", sent);
    }
  }

  /** @return the number of messages delivered in this round */
  public synchronized int forwardPending()
  {
    int delivered = 0;
    for (OutboxMessage message : repository.findByStatusOrderByIdAsc(OutboxStatus.PENDING))
    {
      try
      {
        Object body = payloadFactory.build(message);
        int status = centralClient.post(message.getType().centralPath(), body);
        if ((status >= 200 && status < 300) || status == 409)
        {
          message.markSent();
          delivered++;
        }
        else if (status == 400)
        {
          message.markFailed("Rejected by central server (HTTP 400)");
        }
        else
        {
          message.markRetry("Central server answered HTTP " + status);
        }
        repository.save(message);
      }
      catch (NoSuchElementException e)
      {
        message.markFailed(e.getMessage());
        repository.save(message);
      }
      catch (RestClientException e)
      {
        message.markRetry("Central server unreachable: " + e.getMessage());
        repository.save(message);
        log.debug("Central server unreachable, will retry later", e);
        break; // no point trying the rest right now
      }
    }
    return delivered;
  }
}
