package dk.via.pro3.slaughterhouseserver.service;

import dk.via.pro3.slaughterhouseserver.Entities.Animal;
import dk.via.pro3.slaughterhouseserver.Entities.Part;
import dk.via.pro3.slaughterhouseserver.Entities.PartType;
import dk.via.pro3.slaughterhouseserver.Entities.Tray;
import dk.via.pro3.slaughterhouseserver.dto.PartRegistration;
import dk.via.pro3.slaughterhouseserver.dto.PartView;
import dk.via.pro3.slaughterhouseserver.dto.TrayRegistration;
import dk.via.pro3.slaughterhouseserver.dto.TrayView;
import dk.via.pro3.slaughterhouseserver.exception.ConflictException;
import dk.via.pro3.slaughterhouseserver.exception.NotFoundException;
import dk.via.pro3.slaughterhouseserver.exception.ValidationException;
import dk.via.pro3.slaughterhouseserver.repository.AnimalRepository;
import dk.via.pro3.slaughterhouseserver.repository.PartRepository;
import dk.via.pro3.slaughterhouseserver.repository.PartTypeRepository;
import dk.via.pro3.slaughterhouseserver.repository.TrayRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Central-side logic for station 2: trays and the parts cut from animals.
 * Station 2 already validates locally; the server validates again because it is
 * the only place that knows about the animals registered by station 1.
 */
@Service
public class CuttingService
{
  private final TrayRepository trayRepository;
  private final PartRepository partRepository;
  private final PartTypeRepository partTypeRepository;
  private final AnimalRepository animalRepository;

  public CuttingService(TrayRepository trayRepository, PartRepository partRepository,
      PartTypeRepository partTypeRepository, AnimalRepository animalRepository)
  {
    this.trayRepository = trayRepository;
    this.partRepository = partRepository;
    this.partTypeRepository = partTypeRepository;
    this.animalRepository = animalRepository;
  }

  @Transactional
  public TrayView registerTray(TrayRegistration request)
  {
    if (request == null || request.trayId() <= 0 || request.maxWeightCapacity() <= 0)
    {
      throw new ValidationException("trayId and maxWeightCapacity must be positive");
    }
    if (trayRepository.existsById(request.trayId()))
    {
      throw new ConflictException("Tray " + request.trayId() + " is already registered");
    }
    PartType partType = partTypeRepository.findById(request.partTypeId())
        .orElseThrow(() -> new ValidationException("Unknown part type " + request.partTypeId()));

    Tray tray = new Tray(request.maxWeightCapacity(), request.trayId());
    tray.setPartType(partType);
    trayRepository.save(tray);
    return toView(tray);
  }

  @Transactional
  public PartView registerPart(PartRegistration request)
  {
    if (request == null || request.partId() <= 0 || request.weight() <= 0)
    {
      throw new ValidationException("partId and weight must be positive");
    }
    if (partRepository.existsById(request.partId()))
    {
      throw new ConflictException("Part " + request.partId() + " is already registered");
    }
    PartType partType = partTypeRepository.findById(request.partTypeId())
        .orElseThrow(() -> new ValidationException("Unknown part type " + request.partTypeId()));
    // 404s: station 1 / the tray registration may not have been synchronised yet
    Animal animal = animalRepository.findById(request.animalId())
        .orElseThrow(() -> new NotFoundException("Animal " + request.animalId() + " is not registered (yet)"));
    Tray tray = trayRepository.findById(request.trayId())
        .orElseThrow(() -> new NotFoundException("Tray " + request.trayId() + " is not registered (yet)"));

    if (tray.getPartType() != null
        && tray.getPartType().getPartTypeId() != partType.getPartTypeId())
    {
      throw new ValidationException("Tray " + tray.getTrayId() + " only holds part type "
          + tray.getPartType().getPartTypeId());
    }
    long currentWeight = partRepository.sumWeightByTrayId(tray.getTrayId());
    if (currentWeight + request.weight() > tray.getMaxWeightCapacity())
    {
      throw new ValidationException("Tray " + tray.getTrayId() + " would exceed its capacity of "
          + tray.getMaxWeightCapacity() + " (currently " + currentWeight + ")");
    }

    LocalDateTime registeredAt =
        request.registeredAt() != null ? request.registeredAt() : LocalDateTime.now();
    Part part = new Part(animal, request.partId(), partType, registeredAt, tray, request.weight());
    partRepository.save(part);
    return new PartView(part.getPartId(), animal.getId(), partType.getPartTypeId(),
        tray.getTrayId(), part.getWeight(), part.getRegisteredAt());
  }

  @Transactional(readOnly = true)
  public TrayView getTray(int trayId)
  {
    return trayRepository.findById(trayId).map(this::toView)
        .orElseThrow(() -> new NotFoundException("Tray " + trayId + " not found"));
  }

  @Transactional(readOnly = true)
  public PartView getPart(int partId)
  {
    Part part = partRepository.findById(partId)
        .orElseThrow(() -> new NotFoundException("Part " + partId + " not found"));
    return new PartView(part.getPartId(), part.getAnimal().getId(),
        part.getPartType().getPartTypeId(), part.getTray().getTrayId(),
        part.getWeight(), part.getRegisteredAt());
  }

  private TrayView toView(Tray tray)
  {
    Integer partTypeId = tray.getPartType() == null ? null : tray.getPartType().getPartTypeId();
    return new TrayView(tray.getTrayId(), partTypeId, tray.getMaxWeightCapacity(),
        partRepository.sumWeightByTrayId(tray.getTrayId()),
        partRepository.findPartIdsByTrayId(tray.getTrayId()));
  }
}
