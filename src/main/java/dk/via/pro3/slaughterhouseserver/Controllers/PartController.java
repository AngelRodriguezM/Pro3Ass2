package dk.via.pro3.slaughterhouseserver.Controllers;

import dk.via.pro3.slaughterhouseserver.dto.PartRegistration;
import dk.via.pro3.slaughterhouseserver.dto.PartView;
import dk.via.pro3.slaughterhouseserver.service.CuttingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/parts")
public class PartController
{
  private final CuttingService cuttingService;

  public PartController(CuttingService cuttingService)
  {
    this.cuttingService = cuttingService;
  }

  @PostMapping
  public ResponseEntity<PartView> registerPart(@RequestBody PartRegistration request)
  {
    return ResponseEntity.status(HttpStatus.CREATED).body(cuttingService.registerPart(request));
  }

  @GetMapping("/{id}")
  public PartView getPart(@PathVariable int id)
  {
    return cuttingService.getPart(id);
  }
}
