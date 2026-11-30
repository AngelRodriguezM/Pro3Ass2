package dk.via.pro3.station.outbox;

/** What kind of registration a message carries, and where the central server accepts it. */
public enum MessageType
{
  ANIMAL("/animals"),
  TRAY("/trays"),
  PART("/parts"),
  PRODUCT("/products");

  private final String centralPath;

  MessageType(String centralPath)
  {
    this.centralPath = centralPath;
  }

  public String centralPath()
  {
    return centralPath;
  }
}
