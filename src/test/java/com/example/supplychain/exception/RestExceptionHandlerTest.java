package com.example.supplychain.exception;

import com.example.supplychain.web.RestExceptionHandler;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class RestExceptionHandlerTest {

  RestExceptionHandler handler = new RestExceptionHandler();

  @Test
  void notFound() {
    ResponseEntity<?> res = handler.handleNotFound(new EntityNotFoundException("missing"));
    assertThat(res.getStatusCode().value()).isEqualTo(404);
  }

  @Test
  void exists() {
    ResponseEntity<?> res = handler.handleExists(new EntityExistsException("dup"));
    assertThat(res.getStatusCode().value()).isEqualTo(409);
  }

  @Test
  void generic() {
    ResponseEntity<?> res = handler.handleGeneric(new RuntimeException("boom"));
    assertThat(res.getStatusCode().value()).isEqualTo(500);
  }
}