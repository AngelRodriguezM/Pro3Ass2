package dk.via.pro3.station;

import dk.via.pro3.station.local.LocalAnimalRepository;
import dk.via.pro3.station.outbox.OutboxForwarder;
import dk.via.pro3.station.outbox.OutboxMessage;
import dk.via.pro3.station.outbox.OutboxRepository;
import dk.via.pro3.station.outbox.OutboxStatus;
import dk.via.pro3.station.registration.AnimalRequest;
import dk.via.pro3.station.registration.RegistrationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The key requirement: a station keeps working when the network is down.
 * The test configuration points the station at a port where nothing is listening.
 */
@SpringBootTest
class OfflineStationIntegrationTest
{
  @Autowired RegistrationService registrationService;
  @Autowired LocalAnimalRepository animals;
  @Autowired OutboxRepository outbox;
  @Autowired OutboxForwarder forwarder;

  @Test
  void registrationSucceeds_andIsQueued_whileCentralServerIsUnreachable()
  {
    registrationService.register(new AnimalRequest(7, 110_000, 1, null));

    assertTrue(animals.existsById(7), "stored in the station's own database");
    assertEquals(0, forwarder.forwardPending(), "nothing can be delivered");

    List<OutboxMessage> pending = outbox.findByStatusOrderByIdAsc(OutboxStatus.PENDING);
    assertEquals(1, pending.size(), "still waiting to be delivered");
    assertEquals(7, pending.get(0).getEntityId());
    assertEquals(1, pending.get(0).getAttempts());
  }
}
