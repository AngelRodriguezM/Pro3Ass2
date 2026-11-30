package dk.via.pro3.station.outbox;

import dk.via.pro3.station.local.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

/** Turns an outbox message back into the JSON body for the central server. */
@Component
public class OutboxPayloadFactory
{
  private final LocalAnimalRepository animals;
  private final LocalTrayRepository trays;
  private final LocalPartRepository parts;
  private final LocalProductRepository products;

  public OutboxPayloadFactory(LocalAnimalRepository animals, LocalTrayRepository trays,
      LocalPartRepository parts, LocalProductRepository products)
  {
    this.animals = animals;
    this.trays = trays;
    this.parts = parts;
    this.products = products;
  }

  @Transactional(readOnly = true)
  public Object build(OutboxMessage message)
  {
    int id = message.getEntityId();
    return switch (message.getType())
    {
      case ANIMAL -> animals.findById(id)
          .map(a -> new Payloads.AnimalPayload(a.getId(), a.getWeight(), a.getSupplierId(),
              a.getArrivalTime(), a.getRegisteredAt()))
          .orElseThrow(() -> missing(message));
      case TRAY -> trays.findById(id)
          .map(t -> new Payloads.TrayPayload(t.getTrayId(), t.getPartTypeId(), t.getMaxWeightCapacity()))
          .orElseThrow(() -> missing(message));
      case PART -> parts.findById(id)
          .map(p -> new Payloads.PartPayload(p.getPartId(), p.getAnimalId(), p.getPartTypeId(),
              p.getTrayId(), p.getWeight(), p.getRegisteredAt()))
          .orElseThrow(() -> missing(message));
      case PRODUCT -> products.findById(id)
          .map(p -> new Payloads.ProductPayload(p.getProductId(), p.getProductTypeId(),
              List.copyOf(p.getTrayIds()), p.getPackedAt()))
          .orElseThrow(() -> missing(message));
    };
  }

  private static NoSuchElementException missing(OutboxMessage m)
  {
    return new NoSuchElementException(m.getType() + " " + m.getEntityId() + " no longer exists locally");
  }
}
