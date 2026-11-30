package dk.via.pro3.station;

import dk.via.pro3.station.cutting.CuttingService;
import dk.via.pro3.station.cutting.PartRequest;
import dk.via.pro3.station.local.LocalPart;
import dk.via.pro3.station.local.LocalPartRepository;
import dk.via.pro3.station.local.LocalTray;
import dk.via.pro3.station.local.LocalTrayRepository;
import dk.via.pro3.station.outbox.MessageType;
import dk.via.pro3.station.outbox.OutboxService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CuttingServiceTest
{
  private final LocalTrayRepository trays = mock(LocalTrayRepository.class);
  private final LocalPartRepository parts = mock(LocalPartRepository.class);
  private final OutboxService outbox = mock(OutboxService.class);
  private final CuttingService service = new CuttingService(trays, parts, outbox);

  @BeforeEach
  void setUp()
  {
    when(trays.findById(100)).thenReturn(Optional.of(new LocalTray(100, 1, 10_000)));
    when(parts.save(any(LocalPart.class))).thenAnswer(i -> i.getArgument(0));
  }

  @Test
  void registerPart_storesLocally_andQueuesForCentral()
  {
    when(parts.sumWeightByTrayId(100)).thenReturn(2_000L);

    LocalPart part = service.registerPart(new PartRequest(1, 7, 1, 100, 8_000));

    assertEquals(7, part.getAnimalId());
    verify(outbox).enqueue(MessageType.PART, 1);
  }

  @Test
  void registerPart_rejected_whenTrayIsFull()
  {
    when(parts.sumWeightByTrayId(100)).thenReturn(2_001L);

    assertThrows(IllegalArgumentException.class,
        () -> service.registerPart(new PartRequest(1, 7, 1, 100, 8_000)));
    verifyNoInteractions(outbox);
  }

  @Test
  void registerPart_rejected_whenPartTypeDiffersFromTray()
  {
    assertThrows(IllegalArgumentException.class,
        () -> service.registerPart(new PartRequest(1, 7, 2, 100, 500)));
  }

  @Test
  void registerPart_rejected_whenTrayUnknown()
  {
    assertThrows(NoSuchElementException.class,
        () -> service.registerPart(new PartRequest(1, 7, 1, 999, 500)));
  }
}
