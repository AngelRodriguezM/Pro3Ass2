package dk.via.pro3.slaughterhouseserver.service;

import dk.via.pro3.slaughterhouseserver.Entities.Animal;
import dk.via.pro3.slaughterhouseserver.repository.AnimalRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnimalServiceTest
{
  @Mock AnimalRepository animalRepository;
  @InjectMocks AnimalService animalService;

  @Test
  void createAnimal_conflict_whenRegistrationNumberExists()
  {
    Animal a = new Animal();
    a.setId(1);
    a.setWeight(100);
    when(animalRepository.existsById(1)).thenReturn(true);

    assertEquals(HttpStatus.CONFLICT, animalService.createAnimal(a).getStatusCode());
  }

  @Test
  void createAnimal_badRequest_whenSupplierUnknown()
  {
    Animal a = new Animal();
    a.setId(1);
    a.setWeight(100);
    a.setSupplierId(42);
    when(animalRepository.supplierExists(42)).thenReturn(false);

    assertEquals(HttpStatus.BAD_REQUEST, animalService.createAnimal(a).getStatusCode());
  }

  @Test
  void createAnimal_setsTimestamps_andSaves()
  {
    Animal a = new Animal();
    a.setId(1);
    a.setWeight(100);
    a.setSupplierId(3);
    when(animalRepository.supplierExists(3)).thenReturn(true);
    when(animalRepository.save(a)).thenReturn(a);

    ResponseEntity<Animal> response = animalService.createAnimal(a);

    assertEquals(HttpStatus.CREATED, response.getStatusCode());
    assertNotNull(a.getRegisteredAt());
    assertEquals(a.getRegisteredAt(), a.getArrivalTime());
  }

  @Test
  void getDateRegistered_queriesWholeDay()
  {
    when(animalRepository.findByRegisteredAtGreaterThanEqualAndRegisteredAtLessThan(
        LocalDate.of(2026, 11, 15).atStartOfDay(), LocalDate.of(2026, 11, 16).atStartOfDay()))
        .thenReturn(List.of(new Animal()));

    assertEquals(1, animalService.getDateRegistered("2026-11-15").size());
  }

  @Test
  void getDateRegistered_rejectsBadDate()
  {
    assertThrows(IllegalArgumentException.class, () -> animalService.getDateRegistered("15/11/2026"));
  }

  @Test
  void getAnimalBySupplier_usesIdWhenNumeric_nameOtherwise()
  {
    animalService.getAnimalBySupplier("3");
    animalService.getAnimalBySupplier("Hansen Farm");
    verify(animalRepository).findBySupplierId(3);
    verify(animalRepository).findBySupplierNameIgnoreCase("Hansen Farm");
  }
}
