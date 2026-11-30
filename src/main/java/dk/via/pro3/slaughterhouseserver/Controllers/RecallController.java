package dk.via.pro3.slaughterhouseserver.Controllers;

import dk.via.pro3.slaughterhouseserver.dto.RecallResponse;
import dk.via.pro3.slaughterhouseserver.exception.NotFoundException;
import dk.via.pro3.slaughterhouseserver.service.AnimalService;
import dk.via.pro3.slaughterhouseserver.service.TraceabilityService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Recall functionality for users outside the slaughterhouse (the external portal).
 * It reuses the same traceability logic as the gRPC service, but over plain
 * HTTPS/JSON so that a browser-based portal can call it.
 */
@RestController
@RequestMapping("/recall")
public class RecallController
{
  private final TraceabilityService traceabilityService;
  private final AnimalService animalService;

  public RecallController(TraceabilityService traceabilityService, AnimalService animalService)
  {
    this.traceabilityService = traceabilityService;
    this.animalService = animalService;
  }

  /** All products that may contain parts of the given animal. */
  @GetMapping("/animals/{animalId}")
  public RecallResponse recallAnimal(@PathVariable int animalId)
  {
    if (animalService.getAnimalById(animalId).isEmpty())
    {
      throw new NotFoundException("Animal " + animalId + " not found");
    }
    return new RecallResponse(animalId, traceabilityService.getProductsForAnimal(animalId));
  }

  /** All animals whose parts may be in the given product. */
  @GetMapping("/products/{productId}/animals")
  public List<Integer> animalsInProduct(@PathVariable int productId)
  {
    return traceabilityService.getAnimalsForProduct(productId);
  }
}
