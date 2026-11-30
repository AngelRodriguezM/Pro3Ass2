package dk.via.pro3.slaughterhouseserver.exception;

/** The entity is already registered. Mapped to 409. Stations treat this as "already delivered". */
public class ConflictException extends RuntimeException
{
  public ConflictException(String message)
  {
    super(message);
  }
}
