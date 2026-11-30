package dk.via.pro3.station.outbox;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;

/** Thin HTTP client for the central server's REST API. */
@Component
public class CentralClient
{
  private final RestClient restClient;

  public CentralClient(@Value("${station.central-url}") String centralUrl)
  {
    SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
    factory.setConnectTimeout(Duration.ofSeconds(2));
    factory.setReadTimeout(Duration.ofSeconds(5));
    this.restClient = RestClient.builder().baseUrl(centralUrl).requestFactory(factory).build();
  }

  /**
   * POSTs the body and returns the HTTP status code.
   *
   * @throws RestClientException if the server cannot be reached at all
   */
  public int post(String path, Object body)
  {
    return restClient.post().uri(path)
        .contentType(MediaType.APPLICATION_JSON)
        .body(body)
        .exchange((request, response) -> response.getStatusCode().value());
  }
}
