package dk.via.pro3.station.registration;

import dk.via.pro3.station.local.LocalAnimal;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/animals")
@ConditionalOnProperty(name = "station.role", havingValue = "registration")
public class RegistrationController
{
  private final RegistrationService service;

  public RegistrationController(RegistrationService service)
  {
    this.service = service;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public LocalAnimal register(@RequestBody AnimalRequest request)
  {
    return service.register(request);
  }

  @GetMapping
  public List<LocalAnimal> all()
  {
    return service.all();
  }

  @GetMapping("/{id}")
  public LocalAnimal get(@PathVariable int id)
  {
    return service.get(id);
  }
}
