package com.ottech.mezani.shared.exception;

import com.ottech.mezani.shared.dto.ApiResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(ResponseStatusException.class)
  public ResponseEntity<ApiResponse<Void>> status(ResponseStatusException e) {
    return fail(e.getStatusCode(), e.getReason() == null ? "Not found" : e.getReason());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiResponse<Void>> invalid(MethodArgumentNotValidException e) {
    var f = e.getBindingResult().getFieldErrors().get(0);
    return fail(HttpStatus.BAD_REQUEST, f.getField() + " " + f.getDefaultMessage());
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<ApiResponse<Void>> duplicate(DataIntegrityViolationException e) {
    return fail(HttpStatus.CONFLICT, "That record already exists");
  }

  private ResponseEntity<ApiResponse<Void>> fail(HttpStatusCode code, String message) {
    return ResponseEntity.status(code).body(new ApiResponse<>(false, message, null));
  }
}
