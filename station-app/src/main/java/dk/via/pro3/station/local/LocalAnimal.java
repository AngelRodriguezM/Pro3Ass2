package dk.via.pro3.station.local;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** Station 1's own record of an animal it has weighed and registered. */
@Entity
@Table(name = "local_animal")
public class LocalAnimal
{
  @Id
  private int id; // registration number
  private int weight;
  private int supplierId; // origin (farm)
  private LocalDateTime arrivalTime;
  private LocalDateTime registeredAt;

  protected LocalAnimal()
  {
  }

  public LocalAnimal(int id, int weight, int supplierId, LocalDateTime arrivalTime,
      LocalDateTime registeredAt)
  {
    this.id = id;
    this.weight = weight;
    this.supplierId = supplierId;
    this.arrivalTime = arrivalTime;
    this.registeredAt = registeredAt;
  }

  public int getId() { return id; }
  public int getWeight() { return weight; }
  public int getSupplierId() { return supplierId; }
  public LocalDateTime getArrivalTime() { return arrivalTime; }
  public LocalDateTime getRegisteredAt() { return registeredAt; }
}
