package dk.via.pro3.station.registration;

import dk.via.pro3.station.local.LocalAnimal;
import dk.via.pro3.station.local.LocalAnimalRepository;
import dk.via.pro3.station.outbox.MessageType;
import dk.via.pro3.station.outbox.OutboxService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

/** Station 1: weigh and register arriving animals. Works without the network. */
@Service
public class RegistrationService
{
  private final LocalAnimalRepository animals;
  private final OutboxService outbox;

  public RegistrationService(LocalAnimalRepository animals, OutboxService outbox)
  {
    this.animals = animals;
    this.outbox = outbox;
  }

  @Transactional
  public LocalAnimal register(AnimalRequest request)
  {
    if (request == null || request.id() <= 0 || request.weight() <= 0 || request.supplierId() <= 0)
    {
      throw new IllegalArgumentException("id, weight and supplierId must be positive");
    }
    if (animals.existsById(request.id()))
    {
      throw new IllegalStateException("Animal " + request.id() + " is already registered");
    }
    LocalDateTime now = LocalDateTime.now();
    LocalAnimal animal = new LocalAnimal(request.id(), request.weight(), request.supplierId(),
        request.arrivalTime() != null ? request.arrivalTime() : now, now);
    animals.save(animal);
    outbox.enqueue(MessageType.ANIMAL, animal.getId());
    return animal;
  }

  public List<LocalAnimal> all()
  {
    return animals.findAll();
  }

  public LocalAnimal get(int id)
  {
    return animals.findById(id).orElseThrow(() -> new NoSuchElementException("Animal " + id + " not found"));
  }
}
