package dk.via.pro3.station.outbox;

public enum OutboxStatus
{
  /** Not delivered yet; will be retried. */
  PENDING,
  /** Accepted by the central server. */
  SENT,
  /** Rejected by the central server (400); needs a person to look at it. */
  FAILED
}
