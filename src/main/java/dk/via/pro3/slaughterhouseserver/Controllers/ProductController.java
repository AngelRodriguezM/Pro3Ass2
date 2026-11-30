package dk.via.pro3.slaughterhouseserver.Controllers;

import dk.via.pro3.slaughterhouseserver.dto.ProductRegistration;
import dk.via.pro3.slaughterhouseserver.dto.ProductView;
import dk.via.pro3.slaughterhouseserver.service.PackingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/products")
public class ProductController
{
  private final PackingService packingService;

  public ProductController(PackingService packingService)
  {
    this.packingService = packingService;
  }

  @PostMapping
  public ResponseEntity<ProductView> registerProduct(@RequestBody ProductRegistration request)
  {
    return ResponseEntity.status(HttpStatus.CREATED).body(packingService.registerProduct(request));
  }

  @GetMapping("/{id}")
  public ProductView getProduct(@PathVariable int id)
  {
    return packingService.getProduct(id);
  }
}
