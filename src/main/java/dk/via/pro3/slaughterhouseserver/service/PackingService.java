package dk.via.pro3.slaughterhouseserver.service;

import dk.via.pro3.slaughterhouseserver.Entities.Product;
import dk.via.pro3.slaughterhouseserver.Entities.ProductType;
import dk.via.pro3.slaughterhouseserver.Entities.ProductTypeRequirement;
import dk.via.pro3.slaughterhouseserver.Entities.Tray;
import dk.via.pro3.slaughterhouseserver.dto.ProductRegistration;
import dk.via.pro3.slaughterhouseserver.dto.ProductView;
import dk.via.pro3.slaughterhouseserver.exception.ConflictException;
import dk.via.pro3.slaughterhouseserver.exception.NotFoundException;
import dk.via.pro3.slaughterhouseserver.exception.ValidationException;
import dk.via.pro3.slaughterhouseserver.repository.ProductRepository;
import dk.via.pro3.slaughterhouseserver.repository.ProductTypeRepository;
import dk.via.pro3.slaughterhouseserver.repository.TrayRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Central-side logic for station 3: products and the trays they were packed from.
 * The product-to-tray links are what make a recall possible.
 */
@Service
public class PackingService
{
  private final ProductRepository productRepository;
  private final ProductTypeRepository productTypeRepository;
  private final TrayRepository trayRepository;

  public PackingService(ProductRepository productRepository,
      ProductTypeRepository productTypeRepository, TrayRepository trayRepository)
  {
    this.productRepository = productRepository;
    this.productTypeRepository = productTypeRepository;
    this.trayRepository = trayRepository;
  }

  @Transactional
  public ProductView registerProduct(ProductRegistration request)
  {
    if (request == null || request.productId() <= 0)
    {
      throw new ValidationException("productId must be positive");
    }
    if (request.trayIds() == null || request.trayIds().isEmpty())
    {
      throw new ValidationException("A product must reference at least one tray");
    }
    if (productRepository.existsById(request.productId()))
    {
      throw new ConflictException("Product " + request.productId() + " is already registered");
    }
    ProductType productType = productTypeRepository.findById(request.productTypeId())
        .orElseThrow(() -> new ValidationException("Unknown product type " + request.productTypeId()));

    Set<Integer> wantedTrayIds = new LinkedHashSet<>(request.trayIds());
    List<Tray> trays = trayRepository.findAllById(wantedTrayIds);
    if (trays.size() != wantedTrayIds.size())
    {
      Set<Integer> found = trays.stream().map(Tray::getTrayId).collect(Collectors.toSet());
      wantedTrayIds.removeAll(found);
      // station 2 may not have synchronised these trays yet
      throw new NotFoundException("Trays not registered (yet): " + wantedTrayIds);
    }

    checkRequirements(productType, trays);

    LocalDateTime packedAt = request.packedAt() != null ? request.packedAt() : LocalDateTime.now();
    Product product = new Product(packedAt, request.productId(), productType,
        LocalDateTime.now(), trays);
    productRepository.save(product);
    return toView(product);
  }

  @Transactional(readOnly = true)
  public ProductView getProduct(int productId)
  {
    return productRepository.findById(productId).map(this::toView)
        .orElseThrow(() -> new NotFoundException("Product " + productId + " not found"));
  }

  /**
   * Products link to trays, not individual parts, so the check is on part types:
   * every tray must hold a part type the product type asks for, and every required
   * part type must be covered by at least one tray. A product type without
   * requirements accepts any trays.
   */
  private void checkRequirements(ProductType productType, List<Tray> trays)
  {
    List<ProductTypeRequirement> requirements = productType.getRequirements();
    if (requirements == null || requirements.isEmpty())
    {
      return;
    }
    Set<Integer> required = requirements.stream()
        .map(r -> r.getPartType().getPartTypeId()).collect(Collectors.toSet());
    Set<Integer> supplied = trays.stream()
        .filter(t -> t.getPartType() != null)
        .map(t -> t.getPartType().getPartTypeId()).collect(Collectors.toSet());

    Set<Integer> unexpected = new LinkedHashSet<>(supplied);
    unexpected.removeAll(required);
    if (!unexpected.isEmpty())
    {
      throw new ValidationException("Product type " + productType.getName()
          + " does not contain part types " + unexpected);
    }
    Set<Integer> missing = new LinkedHashSet<>(required);
    missing.removeAll(supplied);
    if (!missing.isEmpty())
    {
      throw new ValidationException("Product type " + productType.getName()
          + " is missing part types " + missing);
    }
  }

  private ProductView toView(Product product)
  {
    List<Integer> trayIds = product.getTrays().stream().map(Tray::getTrayId).toList();
    return new ProductView(product.getProductId(), product.getProductType().getProductTypeId(),
        trayIds, product.getPackedAt(), product.getRegisteredAt());
  }
}
