package com.example.supplychain.validation;

import com.example.supplychain.dto.MovementDtos;
import com.example.supplychain.dto.ProductDtos;
import jakarta.validation.*;
import org.junit.jupiter.api.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class DtoValidationTest {

  static Validator validator;

  @BeforeAll
  static void setup() {
    ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
    validator = factory.getValidator();
  }

  @Test
  void productDto_validation() {
    var ok = new ProductDtos.CreateRequest(UUID.randomUUID(), "FOOD",
        LocalDate.parse("2025-09-01"), "NL");
    assertThat(validator.validate(ok)).isEmpty();

    var bad = new ProductDtos.CreateRequest(null, "", null, "");
    Set<ConstraintViolation<ProductDtos.CreateRequest>> v = validator.validate(bad);
    assertThat(v).isNotEmpty();
  }

  @Test
  void movementDto_validation() {
    var ok = new MovementDtos.CreateRequest(UUID.randomUUID(), "A", "B",
        Instant.parse("2025-09-18T10:00:00Z"));
    assertThat(validator.validate(ok)).isEmpty();

    var bad = new MovementDtos.CreateRequest(null, "", "", null);
    assertThat(validator.validate(bad)).isNotEmpty();
  }
}