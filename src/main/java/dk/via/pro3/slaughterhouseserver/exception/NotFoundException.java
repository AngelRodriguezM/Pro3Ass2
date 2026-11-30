package dk.via.pro3.slaughterhouseserver.exception;

/**
 * Something the request refers to does not exist (yet). Mapped to 404.
 * Stations treat 404 as "try again later": the other station may simply not
 * have synchronised its data to the central server yet.
 */
public class NotFoundException extends RuntimeException
{
  public NotFoundException(String message)
  {
    super(message);
  }
}
