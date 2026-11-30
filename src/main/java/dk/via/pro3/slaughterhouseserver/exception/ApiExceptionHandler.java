package dk.via.pro3.slaughterhouseserver.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler
{
  @ExceptionHandler(NotFoundException.class)
  public ResponseEntity<Map<String, String>> notFound(NotFoundException e)
  {
    return body(HttpStatus.NOT_FOUND, e);
  }

  @ExceptionHandler(ValidationException.class)
  public ResponseEntity<Map<String, String>> invalid(ValidationException e)
  {
    return body(HttpStatus.BAD_REQUEST, e);
  }

  @ExceptionHandler(ConflictException.class)
  public ResponseEntity<Map<String, String>> conflict(ConflictException e)
  {
    return body(HttpStatus.CONFLICT, e);
  }

  private ResponseEntity<Map<String, String>> body(HttpStatus status, RuntimeException e)
  {
    return ResponseEntity.status(status).body(Map.of("error", String.valueOf(e.getMessage())));
  }
}
