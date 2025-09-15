package ddns.hdmccullough.ffk.api;

import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.persistence.EntityNotFoundException;

@RestControllerAdvice
class ApiErrors {

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ProblemDetail onValidation(MethodArgumentNotValidException ex) {
    var pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
    pd.setTitle("Validation failed");
    var errors = ex.getBindingResult().getFieldErrors().stream()
        .map(e -> Map.of(
            "field", e.getField(),
            "code", e.getCode(),
            "message", e.getDefaultMessage()))
        .toList();
    pd.setProperty("errors", errors);
    return pd;
  }

  @ExceptionHandler(EntityNotFoundException.class)
  ProblemDetail onNotFound(EntityNotFoundException ex) {
    var pd = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
    pd.setTitle("Resource not found");
    pd.setDetail(ex.getMessage());
    return pd;
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  ProblemDetail onConflict(DataIntegrityViolationException ex) {
    var pd = ProblemDetail.forStatus(HttpStatus.CONFLICT);
    pd.setTitle("Conflict");
    pd.setDetail(ex.getMostSpecificCause() != null
        ? ex.getMostSpecificCause().getMessage()
        : ex.getMessage());
    return pd;
  }

  @ExceptionHandler(IllegalArgumentException.class)
  ProblemDetail onBadRequest(IllegalArgumentException ex) {
    var pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
    pd.setTitle("Bad request");
    pd.setDetail(ex.getMessage());
    return pd;
  }
}
