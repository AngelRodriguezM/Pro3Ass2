package dk.via.pro3.slaughterhouseserver.service;

import dk.via.pro3.slaughterhouseserver.Entities.Animal;
import dk.via.pro3.slaughterhouseserver.Entities.Part;
import dk.via.pro3.slaughterhouseserver.Entities.PartType;
import dk.via.pro3.slaughterhouseserver.Entities.Tray;
import dk.via.pro3.slaughterhouseserver.dto.PartRegistration;
import dk.via.pro3.slaughterhouseserver.dto.PartView;
import dk.via.pro3.slaughterhouseserver.dto.TrayRegistration;
import dk.via.pro3.slaughterhouseserver.exception.ConflictException;
import dk.via.pro3.slaughterhouseserver.exception.NotFoundException;
import dk.via.pro3.slaughterhouseserver.exception.ValidationException;
import dk.via.pro3.slaughterhouseserver.repository.AnimalRepository;
import dk.via.pro3.slaughterhouseserver.repository.PartRepository;
import dk.via.pro3.slaughterhouseserver.repository.PartTypeRepository;
import dk.via.pro3.slaughterhouseserver.repository.TrayRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CuttingServiceTest
{
  @Mock TrayRepository trayRepository;
  @Mock PartRepository partRepository;
  @Mock PartTypeRepository partTypeRepository;
  @Mock AnimalRepository animalRepository;

  CuttingService service;
  PartType loin = new PartType("Pork loin", "Loin", 1);
  PartType ham = new PartType("Pork ham", "Ham", 2);
  Animal animal = new Animal();
  Tray loinTray = new Tray(20000, 100);

  @BeforeEach
  void setUp()
  {
    service = new CuttingService(trayRepository, partRepository, partTypeRepository, animalRepository);
    animal.setId(7);
    loinTray.setPartType(loin);
  }

  @Test
  void registerPart_savesPart_whenTrayHasRoom()
  {
    when(partRepository.existsById(1)).thenReturn(false);
    when(partTypeRepository.findById(1)).thenReturn(Optional.of(loin));
    when(animalRepository.findById(7)).thenReturn(Optional.of(animal));
    when(trayRepository.findById(100)).thenReturn(Optional.of(loinTray));
    when(partRepository.sumWeightByTrayId(100)).thenReturn(15000L);

    PartView view = service.registerPart(new PartRegistration(1, 7, 1, 100, 5000, null));

    assertEquals(7, view.animalId());
    assertEquals(100, view.trayId());
    assertNotNull(view.registeredAt());
    verify(partRepository).save(any(Part.class));
  }

  @Test
  void registerPart_rejected_whenTrayWouldBeOverCapacity()
  {
    when(partTypeRepository.findById(1)).thenReturn(Optional.of(loin));
    when(animalRepository.findById(7)).thenReturn(Optional.of(animal));
    when(trayRepository.findById(100)).thenReturn(Optional.of(loinTray));
    when(partRepository.sumWeightByTrayId(100)).thenReturn(15001L);

    assertThrows(ValidationException.class,
        () -> service.registerPart(new PartRegistration(1, 7, 1, 100, 5000, null)));
    verify(partRepository, never()).save(any());
  }

  @Test
  void registerPart_rejected_whenPartTypeDoesNotMatchTray()
  {
    when(partTypeRepository.findById(2)).thenReturn(Optional.of(ham));
    when(animalRepository.findById(7)).thenReturn(Optional.of(animal));
    when(trayRepository.findById(100)).thenReturn(Optional.of(loinTray));

    assertThrows(ValidationException.class,
        () -> service.registerPart(new PartRegistration(1, 7, 2, 100, 500, null)));
  }

  @Test
  void registerPart_notFound_whenAnimalNotSynchronisedYet()
  {
    when(partTypeRepository.findById(1)).thenReturn(Optional.of(loin));
    when(animalRepository.findById(7)).thenReturn(Optional.empty());

    assertThrows(NotFoundException.class,
        () -> service.registerPart(new PartRegistration(1, 7, 1, 100, 500, null)));
  }

  @Test
  void registerPart_conflict_whenAlreadyRegistered()
  {
    when(partRepository.existsById(1)).thenReturn(true);
    assertThrows(ConflictException.class,
        () -> service.registerPart(new PartRegistration(1, 7, 1, 100, 500, null)));
  }

  @Test
  void registerTray_rejectsNonPositiveCapacity()
  {
    assertThrows(ValidationException.class,
        () -> service.registerTray(new TrayRegistration(100, 1, 0)));
  }

  @Test
  void registerTray_rejectsUnknownPartType()
  {
    when(partTypeRepository.findById(99)).thenReturn(Optional.empty());
    assertThrows(ValidationException.class,
        () -> service.registerTray(new TrayRegistration(100, 99, 20000)));
  }
}
