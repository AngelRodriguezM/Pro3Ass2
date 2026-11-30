package dk.via.pro3.station.outbox;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OutboxService
{
  private final OutboxRepository repository;

  public OutboxService(OutboxRepository repository)
  {
    this.repository = repository;
  }

  /** Must be called inside the transaction that saves the local entity. */
  @Transactional(propagation = Propagation.MANDATORY)
  public void enqueue(MessageType type, int entityId)
  {
    repository.save(new OutboxMessage(type, entityId));
  }
}
