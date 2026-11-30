package dk.via.pro3.station;

import dk.via.pro3.station.outbox.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.ResourceAccessException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class OutboxForwarderTest
{
  private final OutboxRepository repository = mock(OutboxRepository.class);
  private final OutboxPayloadFactory payloadFactory = mock(OutboxPayloadFactory.class);
  private final CentralClient client = mock(CentralClient.class);
  private final OutboxForwarder forwarder = new OutboxForwarder(repository, payloadFactory, client);

  private final OutboxMessage tray = new OutboxMessage(MessageType.TRAY, 100);
  private final OutboxMessage part = new OutboxMessage(MessageType.PART, 1);

  @BeforeEach
  void setUp()
  {
    when(repository.findByStatusOrderByIdAsc(OutboxStatus.PENDING)).thenReturn(List.of(tray, part));
    when(payloadFactory.build(any())).thenReturn(new Object());
  }

  @Test
  void centralDown_keepsMessagesPending_andStopsTheRound()
  {
    when(client.post(any(), any())).thenThrow(new ResourceAccessException("Connection refused"));

    assertEquals(0, forwarder.forwardPending());

    assertEquals(OutboxStatus.PENDING, tray.getStatus());
    assertEquals(1, tray.getAttempts());
    assertTrue(tray.getLastError().contains("unreachable"));
    assertEquals(0, part.getAttempts(), "should not hammer a server that is down");
    verify(client, times(1)).post(any(), any());
  }

  @Test
  void created_and_conflict_bothCountAsDelivered()
  {
    when(client.post(eq("/trays"), any())).thenReturn(201);
    when(client.post(eq("/parts"), any())).thenReturn(409); // sent before, reply was lost

    assertEquals(2, forwarder.forwardPending());
    assertEquals(OutboxStatus.SENT, tray.getStatus());
    assertEquals(OutboxStatus.SENT, part.getStatus());
  }

  @Test
  void notFound_isRetriedLater_badRequest_isFailed()
  {
    when(client.post(eq("/trays"), any())).thenReturn(400);
    when(client.post(eq("/parts"), any())).thenReturn(404); // animal not synced from station 1 yet

    assertEquals(0, forwarder.forwardPending());
    assertEquals(OutboxStatus.FAILED, tray.getStatus());
    assertEquals(OutboxStatus.PENDING, part.getStatus());
    assertEquals(1, part.getAttempts());
  }
}
