package dk.via.pro3.station.outbox;

import java.time.LocalDateTime;
import java.util.List;

/** JSON bodies sent to the central server. They match the central server's request formats. */
public final class Payloads
{
  private Payloads()
  {
  }

  public record AnimalPayload(int id, int weight, int supplierId,
                              LocalDateTime arrivalTime, LocalDateTime registeredAt) {}

  public record TrayPayload(int trayId, int partTypeId, int maxWeightCapacity) {}

  public record PartPayload(int partId, int animalId, int partTypeId, int trayId,
                            int weight, LocalDateTime registeredAt) {}

  public record ProductPayload(int productId, int productTypeId, List<Integer> trayIds,
                               LocalDateTime packedAt) {}
}
