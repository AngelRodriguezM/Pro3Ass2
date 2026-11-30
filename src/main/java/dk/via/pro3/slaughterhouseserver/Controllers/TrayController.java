package dk.via.pro3.slaughterhouseserver.Controllers;

import dk.via.pro3.slaughterhouseserver.dto.TrayRegistration;
import dk.via.pro3.slaughterhouseserver.dto.TrayView;
import dk.via.pro3.slaughterhouseserver.service.CuttingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/trays")
public class TrayController
{
  private final CuttingService cuttingService;

  public TrayController(CuttingService cuttingService)
  {
    this.cuttingService = cuttingService;
  }

  @PostMapping
  public ResponseEntity<TrayView> registerTray(@RequestBody TrayRegistration request)
  {
    return ResponseEntity.status(HttpStatus.CREATED).body(cuttingService.registerTray(request));
  }

  @GetMapping("/{id}")
  public TrayView getTray(@PathVariable int id)
  {
    return cuttingService.getTray(id);
  }
}
