package dk.via.pro3.station.cutting;

import dk.via.pro3.station.local.LocalPart;
import dk.via.pro3.station.local.LocalPartRepository;
import dk.via.pro3.station.local.LocalTray;
import dk.via.pro3.station.local.LocalTrayRepository;
import dk.via.pro3.station.outbox.MessageType;
import dk.via.pro3.station.outbox.OutboxService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Station 2: cut animals into parts and put them in trays.
 * Tray rules (one part type per tray, max weight) are checked locally, because
 * station 2 owns its trays. Whether the animal exists is checked by the central
 * server when the part is synchronised.
 */
@Service
public class CuttingService
{
  private final LocalTrayRepository trays;
  private final LocalPartRepository parts;
  private final OutboxService outbox;

  public CuttingService(LocalTrayRepository trays, LocalPartRepository parts, OutboxService outbox)
  {
    this.trays = trays;
    this.parts = parts;
    this.outbox = outbox;
  }

  @Transactional
  public TrayStatus createTray(TrayRequest request)
  {
    if (request == null || request.trayId() <= 0 || request.partTypeId() <= 0
        || request.maxWeightCapacity() <= 0)
    {
      throw new IllegalArgumentException("trayId, partTypeId and maxWeightCapacity must be positive");
    }
    if (trays.existsById(request.trayId()))
    {
      throw new IllegalStateException("Tray " + request.trayId() + " already exists");
    }
    LocalTray tray = trays.save(new LocalTray(request.trayId(), request.partTypeId(),
        request.maxWeightCapacity()));
    outbox.enqueue(MessageType.TRAY, tray.getTrayId());
    return status(tray);
  }

  @Transactional
  public LocalPart registerPart(PartRequest request)
  {
    if (request == null || request.partId() <= 0 || request.animalId() <= 0 || request.weight() <= 0)
    {
      throw new IllegalArgumentException("partId, animalId and weight must be positive");
    }
    if (parts.existsById(request.partId()))
    {
      throw new IllegalStateException("Part " + request.partId() + " is already registered");
    }
    LocalTray tray = trays.findById(request.trayId())
        .orElseThrow(() -> new NoSuchElementException("Tray " + request.trayId() + " does not exist"));
    if (tray.getPartTypeId() != request.partTypeId())
    {
      throw new IllegalArgumentException("Tray " + tray.getTrayId() + " only holds part type "
          + tray.getPartTypeId());
    }
    long current = parts.sumWeightByTrayId(tray.getTrayId());
    if (current + request.weight() > tray.getMaxWeightCapacity())
    {
      throw new IllegalArgumentException("Tray " + tray.getTrayId() + " is full: "
          + current + " + " + request.weight() + " > " + tray.getMaxWeightCapacity());
    }
    LocalPart part = parts.save(new LocalPart(request.partId(), request.animalId(),
        request.partTypeId(), request.trayId(), request.weight(), LocalDateTime.now()));
    outbox.enqueue(MessageType.PART, part.getPartId());
    return part;
  }

  @Transactional(readOnly = true)
  public List<TrayStatus> allTrays()
  {
    return trays.findAll().stream().map(this::status).toList();
  }

  @Transactional(readOnly = true)
  public TrayStatus tray(int trayId)
  {
    return trays.findById(trayId).map(this::status)
        .orElseThrow(() -> new NoSuchElementException("Tray " + trayId + " not found"));
  }

  public List<LocalPart> allParts()
  {
    return parts.findAll();
  }

  private TrayStatus status(LocalTray tray)
  {
    return new TrayStatus(tray.getTrayId(), tray.getPartTypeId(), tray.getMaxWeightCapacity(),
        parts.sumWeightByTrayId(tray.getTrayId()));
  }
}
