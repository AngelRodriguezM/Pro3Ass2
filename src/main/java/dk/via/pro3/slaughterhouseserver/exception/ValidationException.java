package dk.via.pro3.slaughterhouseserver.exception;

/** The request breaks a business rule and will never succeed. Mapped to 400. */
public class ValidationException extends RuntimeException
{
  public ValidationException(String message)
  {
    super(message);
  }
}
