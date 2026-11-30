package dk.via.pro3.station.local;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A tray at station 2. Station 2 owns its trays, so it can check capacity offline. */
@Entity
@Table(name = "local_tray")
public class LocalTray
{
  @Id
  private int trayId;
  private int partTypeId;
  private int maxWeightCapacity;

  protected LocalTray()
  {
  }

  public LocalTray(int trayId, int partTypeId, int maxWeightCapacity)
  {
    this.trayId = trayId;
    this.partTypeId = partTypeId;
    this.maxWeightCapacity = maxWeightCapacity;
  }

  public int getTrayId() { return trayId; }
  public int getPartTypeId() { return partTypeId; }
  public int getMaxWeightCapacity() { return maxWeightCapacity; }
}
