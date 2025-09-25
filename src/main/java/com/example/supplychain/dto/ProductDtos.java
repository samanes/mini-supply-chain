package com.example.supplychain.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.UUID;

public class ProductDtos {
    public record CreateRequest(
            @NotNull UUID id,
            @NotBlank @Size(max=64) String type,
            @NotNull LocalDate manufacturingDate,
            @NotBlank @Size(max=128) String origin
    ) {}

    public record Response(
            UUID id, String type, LocalDate manufacturingDate, String origin
    ) {}
}
