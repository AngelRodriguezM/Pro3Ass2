package dk.via.pro3.slaughterhouseserver.service;

import dk.via.pro3.slaughterhouseserver.Entities.PartType;
import dk.via.pro3.slaughterhouseserver.Entities.ProductType;
import dk.via.pro3.slaughterhouseserver.Entities.ProductTypeRequirement;
import dk.via.pro3.slaughterhouseserver.Entities.Product;
import dk.via.pro3.slaughterhouseserver.Entities.Tray;
import dk.via.pro3.slaughterhouseserver.dto.ProductRegistration;
import dk.via.pro3.slaughterhouseserver.dto.ProductView;
import dk.via.pro3.slaughterhouseserver.exception.NotFoundException;
import dk.via.pro3.slaughterhouseserver.exception.ValidationException;
import dk.via.pro3.slaughterhouseserver.repository.ProductRepository;
import dk.via.pro3.slaughterhouseserver.repository.ProductTypeRepository;
import dk.via.pro3.slaughterhouseserver.repository.TrayRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PackingServiceTest
{
  @Mock ProductRepository productRepository;
  @Mock ProductTypeRepository productTypeRepository;
  @Mock TrayRepository trayRepository;

  PackingService service;
  PartType leg = new PartType("Leg", "Leg", 1);
  PartType rib = new PartType("Rib", "Rib", 2);
  PartType head = new PartType("Head", "Head", 3);
  ProductType halfAnimal = new ProductType("All parts of half an animal", "Half animal", 10);
  Tray legTray = tray(200, leg);
  Tray ribTray = tray(201, rib);
  Tray headTray = tray(202, head);

  @BeforeEach
  void setUp()
  {
    service = new PackingService(productRepository, productTypeRepository, trayRepository);
    halfAnimal.setRequirements(List.of(
        new ProductTypeRequirement(1, leg, halfAnimal, 2),
        new ProductTypeRequirement(2, rib, halfAnimal, 1)));
    lenient().when(productTypeRepository.findById(10)).thenReturn(Optional.of(halfAnimal));
  }

  @Test
  void registerProduct_linksTrays_whenAllRequiredPartTypesPresent()
  {
    when(trayRepository.findAllById(anyCollection())).thenReturn(List.of(legTray, ribTray));

    ProductView view = service.registerProduct(new ProductRegistration(500, 10, List.of(200, 201), null));

    assertEquals(List.of(200, 201), view.trayIds());
    verify(productRepository).save(any(Product.class));
  }

  @Test
  void registerProduct_rejected_whenRequiredPartTypeMissing()
  {
    when(trayRepository.findAllById(anyCollection())).thenReturn(List.of(legTray));
    assertThrows(ValidationException.class,
        () -> service.registerProduct(new ProductRegistration(500, 10, List.of(200), null)));
  }

  @Test
  void registerProduct_rejected_whenTrayHasWrongPartType()
  {
    when(trayRepository.findAllById(anyCollection())).thenReturn(List.of(legTray, ribTray, headTray));
    assertThrows(ValidationException.class,
        () -> service.registerProduct(new ProductRegistration(500, 10, List.of(200, 201, 202), null)));
  }

  @Test
  void registerProduct_notFound_whenTrayNotSynchronisedYet()
  {
    when(trayRepository.findAllById(anyCollection())).thenReturn(List.of(legTray));
    assertThrows(NotFoundException.class,
        () -> service.registerProduct(new ProductRegistration(500, 10, List.of(200, 201), null)));
  }

  @Test
  void registerProduct_rejected_withoutTrays()
  {
    assertThrows(ValidationException.class,
        () -> service.registerProduct(new ProductRegistration(500, 10, List.of(), null)));
  }

  private static Tray tray(int id, PartType type)
  {
    Tray t = new Tray(20000, id);
    t.setPartType(type);
    return t;
  }
}
