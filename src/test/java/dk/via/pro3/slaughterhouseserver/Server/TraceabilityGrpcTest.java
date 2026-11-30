package dk.via.pro3.slaughterhouseserver.Server;

import dk.via.pro3.slaughterhouseserver.service.TraceabilityService;
import dk.via.slaughterhouse.generated.AnimalListResponse;
import dk.via.slaughterhouse.generated.AnimalRequest;
import dk.via.slaughterhouse.generated.ProductListResponse;
import dk.via.slaughterhouse.generated.ProductRequest;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TraceabilityGrpcTest
{
  private final TraceabilityService service = mock(TraceabilityService.class);
  private final TraceabilityGrpc grpc = new TraceabilityGrpc(service);

  @Test
  void getAnimalsForProduct_returnsAnimalIds()
  {
    when(service.getAnimalsForProduct(500)).thenReturn(List.of(7, 8));
    Recorder<AnimalListResponse> recorder = new Recorder<>();

    grpc.getAnimalsForProduct(ProductRequest.newBuilder().setProductId(500).build(), recorder);

    assertTrue(recorder.completed);
    assertEquals(List.of(7, 8), recorder.values.get(0).getAnimalIdsList());
  }

  @Test
  void getProductsForAnimal_returnsProductIds()
  {
    when(service.getProductsForAnimal(7)).thenReturn(List.of(500));
    Recorder<ProductListResponse> recorder = new Recorder<>();

    grpc.getProductsForAnimal(AnimalRequest.newBuilder().setAnimalId(7).build(), recorder);

    assertTrue(recorder.completed);
    assertEquals(List.of(500), recorder.values.get(0).getProductIdsList());
  }

  /** Minimal StreamObserver that records what the service sends back. */
  private static class Recorder<T> implements StreamObserver<T>
  {
    final List<T> values = new ArrayList<>();
    boolean completed;

    @Override public void onNext(T value) { values.add(value); }
    @Override public void onError(Throwable t) { fail(t); }
    @Override public void onCompleted() { completed = true; }
  }
}
