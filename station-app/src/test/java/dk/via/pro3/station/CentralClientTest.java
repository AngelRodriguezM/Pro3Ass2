package dk.via.pro3.station;

import dk.via.pro3.station.outbox.CentralClient;
import dk.via.pro3.station.outbox.Payloads;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClientException;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/** Runs the real HTTP client against a tiny fake central server. */
class CentralClientTest
{
  private HttpServer server;

  @AfterEach
  void stop()
  {
    if (server != null)
    {
      server.stop(0);
    }
  }

  @Test
  void post_sendsJson_andReturnsStatus() throws IOException
  {
    AtomicReference<String> received = new AtomicReference<>();
    server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
    server.createContext("/animals", exchange -> {
      received.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
      exchange.sendResponseHeaders(201, -1);
      exchange.close();
    });
    server.start();
    CentralClient client = new CentralClient("http://localhost:" + server.getAddress().getPort());

    int status = client.post("/animals",
        new Payloads.AnimalPayload(7, 110_000, 1, LocalDateTime.of(2026, 11, 30, 8, 0), null));

    assertEquals(201, status);
    assertTrue(received.get().contains("\"id\":7"), received.get());
    assertTrue(received.get().contains("\"supplierId\":1"), received.get());
  }

  @Test
  void post_throws_whenCentralUnreachable()
  {
    CentralClient client = new CentralClient("http://localhost:1");
    assertThrows(RestClientException.class, () -> client.post("/animals", "{}"));
  }
}
