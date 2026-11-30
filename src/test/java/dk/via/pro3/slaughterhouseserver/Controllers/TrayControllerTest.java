package dk.via.pro3.slaughterhouseserver.Controllers;

import dk.via.pro3.slaughterhouseserver.dto.TrayRegistration;
import dk.via.pro3.slaughterhouseserver.dto.TrayView;
import dk.via.pro3.slaughterhouseserver.exception.ApiExceptionHandler;
import dk.via.pro3.slaughterhouseserver.exception.ConflictException;
import dk.via.pro3.slaughterhouseserver.exception.NotFoundException;
import dk.via.pro3.slaughterhouseserver.service.CuttingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Checks the HTTP contract the stations rely on (201 / 404 / 409). */
class TrayControllerTest
{
  private final CuttingService service = mock(CuttingService.class);
  private MockMvc mvc;

  @BeforeEach
  void setUp()
  {
    mvc = MockMvcBuilders.standaloneSetup(new TrayController(service))
        .setControllerAdvice(new ApiExceptionHandler()).build();
  }

  @Test
  void post_returns201() throws Exception
  {
    when(service.registerTray(any(TrayRegistration.class)))
        .thenReturn(new TrayView(100, 1, 20000, 0, List.of()));

    mvc.perform(post("/trays").contentType(MediaType.APPLICATION_JSON)
            .content("{\"trayId\":100,\"partTypeId\":1,\"maxWeightCapacity\":20000}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.trayId").value(100));
  }

  @Test
  void post_returns409_whenAlreadyRegistered() throws Exception
  {
    when(service.registerTray(any(TrayRegistration.class))).thenThrow(new ConflictException("dup"));

    mvc.perform(post("/trays").contentType(MediaType.APPLICATION_JSON)
            .content("{\"trayId\":100,\"partTypeId\":1,\"maxWeightCapacity\":20000}"))
        .andExpect(status().isConflict());
  }

  @Test
  void get_returns404_whenUnknown() throws Exception
  {
    when(service.getTray(5)).thenThrow(new NotFoundException("nope"));
    mvc.perform(get("/trays/5")).andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").value("nope"));
  }
}
