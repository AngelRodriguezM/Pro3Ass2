package dk.via.pro3.station.web;

import dk.via.pro3.station.outbox.OutboxForwarder;
import dk.via.pro3.station.outbox.OutboxMessage;
import dk.via.pro3.station.outbox.OutboxRepository;
import dk.via.pro3.station.outbox.OutboxStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Lets the operator see what has not reached the central server yet, and force a sync. */
@RestController
@RequestMapping("/sync")
public class SyncController
{
  private final OutboxRepository repository;
  private final OutboxForwarder forwarder;
  private final String role;

  public SyncController(OutboxRepository repository, OutboxForwarder forwarder,
      @Value("${station.role}") String role)
  {
    this.repository = repository;
    this.forwarder = forwarder;
    this.role = role;
  }

  public record SyncStatus(String station, long pending, long sent, long failed,
                           List<OutboxMessage> notDelivered) {}

  @GetMapping
  public SyncStatus status()
  {
    return new SyncStatus(role,
        repository.countByStatus(OutboxStatus.PENDING),
        repository.countByStatus(OutboxStatus.SENT),
        repository.countByStatus(OutboxStatus.FAILED),
        repository.findByStatusNotOrderByIdAsc(OutboxStatus.SENT));
  }

  @PostMapping("/now")
  public Map<String, Integer> syncNow()
  {
    return Map.of("delivered", forwarder.forwardPending());
  }
}
