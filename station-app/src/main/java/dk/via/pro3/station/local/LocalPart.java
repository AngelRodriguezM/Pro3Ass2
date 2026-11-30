package dk.via.pro3.station.local;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** A part cut at station 2, with a reference to the animal it came from. */
@Entity
@Table(name = "local_part")
public class LocalPart
{
  @Id
  private int partId;
  private int animalId;
  private int partTypeId;
  private int trayId;
  private int weight;
  private LocalDateTime registeredAt;

  protected LocalPart()
  {
  }

  public LocalPart(int partId, int animalId, int partTypeId, int trayId, int weight,
      LocalDateTime registeredAt)
  {
    this.partId = partId;
    this.animalId = animalId;
    this.partTypeId = partTypeId;
    this.trayId = trayId;
    this.weight = weight;
    this.registeredAt = registeredAt;
  }

  public int getPartId() { return partId; }
  public int getAnimalId() { return animalId; }
  public int getPartTypeId() { return partTypeId; }
  public int getTrayId() { return trayId; }
  public int getWeight() { return weight; }
  public LocalDateTime getRegisteredAt() { return registeredAt; }
}
