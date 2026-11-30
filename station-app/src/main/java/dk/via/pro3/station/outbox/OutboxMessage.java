package dk.via.pro3.station.outbox;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * One registration waiting to be delivered to the central server.
 * It is written in the same local transaction as the registration itself
 * (transactional outbox), so nothing is lost if the network or the server is down.
 */
@Entity
@Table(name = "outbox_message")
public class OutboxMessage
{
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  private MessageType type;

  /** Id of the local entity (animal, tray, part or product). */
  private int entityId;

  @Enumerated(EnumType.STRING)
  private OutboxStatus status = OutboxStatus.PENDING;

  private int attempts;

  @Column(length = 1000)
  private String lastError;

  private LocalDateTime createdAt;
  private LocalDateTime sentAt;

  protected OutboxMessage()
  {
  }

  public OutboxMessage(MessageType type, int entityId)
  {
    this.type = type;
    this.entityId = entityId;
    this.createdAt = LocalDateTime.now();
  }

  public void markSent()
  {
    status = OutboxStatus.SENT;
    sentAt = LocalDateTime.now();
    lastError = null;
  }

  public void markFailed(String error)
  {
    status = OutboxStatus.FAILED;
    attempts++;
    lastError = error;
  }

  public void markRetry(String error)
  {
    attempts++;
    lastError = error;
  }

  public Long getId() { return id; }
  public MessageType getType() { return type; }
  public int getEntityId() { return entityId; }
  public OutboxStatus getStatus() { return status; }
  public int getAttempts() { return attempts; }
  public String getLastError() { return lastError; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public LocalDateTime getSentAt() { return sentAt; }
}
