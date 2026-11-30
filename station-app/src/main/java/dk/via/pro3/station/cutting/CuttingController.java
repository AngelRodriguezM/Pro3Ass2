package dk.via.pro3.station.cutting;

import dk.via.pro3.station.local.LocalPart;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@ConditionalOnProperty(name = "station.role", havingValue = "cutting")
public class CuttingController
{
  private final CuttingService service;

  public CuttingController(CuttingService service)
  {
    this.service = service;
  }

  @PostMapping("/trays")
  @ResponseStatus(HttpStatus.CREATED)
  public TrayStatus createTray(@RequestBody TrayRequest request)
  {
    return service.createTray(request);
  }

  @GetMapping("/trays")
  public List<TrayStatus> trays()
  {
    return service.allTrays();
  }

  @GetMapping("/trays/{id}")
  public TrayStatus tray(@PathVariable int id)
  {
    return service.tray(id);
  }

  @PostMapping("/parts")
  @ResponseStatus(HttpStatus.CREATED)
  public LocalPart registerPart(@RequestBody PartRequest request)
  {
    return service.registerPart(request);
  }

  @GetMapping("/parts")
  public List<LocalPart> parts()
  {
    return service.allParts();
  }
}
