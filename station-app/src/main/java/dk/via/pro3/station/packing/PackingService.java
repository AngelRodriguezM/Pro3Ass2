package dk.via.pro3.station.packing;

import dk.via.pro3.station.local.LocalProduct;
import dk.via.pro3.station.local.LocalProductRepository;
import dk.via.pro3.station.outbox.MessageType;
import dk.via.pro3.station.outbox.OutboxService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Station 3: register packed products with references to their trays.
 * Product-type rules ("half an animal" needs all its part types) are checked by the
 * central server, which knows each tray's part type.
 */
@Service
public class PackingService
{
  private final LocalProductRepository products;
  private final OutboxService outbox;

  public PackingService(LocalProductRepository products, OutboxService outbox)
  {
    this.products = products;
    this.outbox = outbox;
  }

  @Transactional
  public LocalProduct register(ProductRequest request)
  {
    if (request == null || request.productId() <= 0 || request.productTypeId() <= 0)
    {
      throw new IllegalArgumentException("productId and productTypeId must be positive");
    }
    if (request.trayIds() == null || request.trayIds().isEmpty())
    {
      throw new IllegalArgumentException("A product must come from at least one tray");
    }
    if (products.existsById(request.productId()))
    {
      throw new IllegalStateException("Product " + request.productId() + " is already registered");
    }
    LocalProduct product = products.save(new LocalProduct(request.productId(),
        request.productTypeId(), request.trayIds().stream().distinct().toList(), LocalDateTime.now()));
    outbox.enqueue(MessageType.PRODUCT, product.getProductId());
    return product;
  }

  @Transactional(readOnly = true)
  public List<LocalProduct> all()
  {
    return products.findAll();
  }
}
