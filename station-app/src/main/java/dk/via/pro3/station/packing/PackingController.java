package dk.via.pro3.station.packing;

import dk.via.pro3.station.local.LocalProduct;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
@ConditionalOnProperty(name = "station.role", havingValue = "packing")
public class PackingController
{
  private final PackingService service;

  public PackingController(PackingService service)
  {
    this.service = service;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public LocalProduct register(@RequestBody ProductRequest request)
  {
    return service.register(request);
  }

  @GetMapping
  public List<LocalProduct> all()
  {
    return service.all();
  }
}
