package dk.via.pro3.slaughterhouseserver;

import dk.via.pro3.slaughterhouseserver.Entities.Animal;
import dk.via.pro3.slaughterhouseserver.Entities.PartType;
import dk.via.pro3.slaughterhouseserver.Entities.ProductType;
import dk.via.pro3.slaughterhouseserver.Entities.ProductTypeRequirement;
import dk.via.pro3.slaughterhouseserver.Entities.Supplier;
import dk.via.pro3.slaughterhouseserver.dto.PartRegistration;
import dk.via.pro3.slaughterhouseserver.dto.ProductRegistration;
import dk.via.pro3.slaughterhouseserver.dto.TrayRegistration;
import dk.via.pro3.slaughterhouseserver.exception.ValidationException;
import dk.via.pro3.slaughterhouseserver.service.AnimalService;
import dk.via.pro3.slaughterhouseserver.service.CuttingService;
import dk.via.pro3.slaughterhouseserver.service.PackingService;
import dk.via.pro3.slaughterhouseserver.service.TraceabilityService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Runs the whole flow against an in-memory H2 database:
 * station 1 registers animals, station 2 cuts them into trays, station 3 packs
 * products, and the recall queries find the right animals/products.
 */
@SpringBootTest
@Transactional
class TraceabilityFlowIntegrationTest
{
  @Autowired EntityManager em;
  @Autowired AnimalService animalService;
  @Autowired CuttingService cuttingService;
  @Autowired PackingService packingService;
  @Autowired TraceabilityService traceabilityService;

  @BeforeEach
  void referenceData()
  {
    em.persist(new Supplier(1, "Hansen Farm"));
    PartType leg = new PartType("Leg", "Leg", 1);
    PartType rib = new PartType("Rib", "Rib", 2);
    em.persist(leg);
    em.persist(rib);
    ProductType legPack = new ProductType("Pack of legs", "Leg pack", 10);
    ProductType halfAnimal = new ProductType("Half an animal", "Half animal", 11);
    em.persist(legPack);
    em.persist(halfAnimal);
    em.persist(new ProductTypeRequirement(1, leg, legPack, 4));
    em.persist(new ProductTypeRequirement(2, leg, halfAnimal, 2));
    em.persist(new ProductTypeRequirement(3, rib, halfAnimal, 1));
    em.flush();
    em.clear();
  }

  @Test
  void recallFindsEveryProductContainingPartsOfAnAnimal()
  {
    // Station 1
    register(7);
    register(8);

    // Station 2: one tray per part type; legs of both animals end up in tray 100
    cuttingService.registerTray(new TrayRegistration(100, 1, 50_000));
    cuttingService.registerTray(new TrayRegistration(101, 2, 50_000));
    cuttingService.registerPart(new PartRegistration(1, 7, 1, 100, 8_000, null));
    cuttingService.registerPart(new PartRegistration(2, 8, 1, 100, 8_000, null));
    cuttingService.registerPart(new PartRegistration(3, 8, 2, 101, 5_000, null));

    // Station 3
    packingService.registerProduct(new ProductRegistration(500, 10, List.of(100), null));
    packingService.registerProduct(new ProductRegistration(501, 11, List.of(100, 101), null));
    em.flush();

    assertThat(traceabilityService.getProductsForAnimal(7)).containsExactlyInAnyOrder(500, 501);
    assertThat(traceabilityService.getProductsForAnimal(8)).containsExactlyInAnyOrder(500, 501);
    assertThat(traceabilityService.getAnimalsForProduct(501)).containsExactlyInAnyOrder(7, 8);
  }

  @Test
  void trayCapacityIsEnforcedAgainstTheDatabase()
  {
    register(7);
    cuttingService.registerTray(new TrayRegistration(100, 1, 10_000));
    cuttingService.registerPart(new PartRegistration(1, 7, 1, 100, 8_000, null));
    em.flush();

    assertThrows(ValidationException.class,
        () -> cuttingService.registerPart(new PartRegistration(2, 7, 1, 100, 3_000, null)));
  }

  private void register(int id)
  {
    Animal animal = new Animal();
    animal.setId(id);
    animal.setWeight(110_000);
    animal.setSupplierId(1);
    animal.setRegisteredAt(LocalDateTime.now());
    animalService.createAnimal(animal);
  }
}
