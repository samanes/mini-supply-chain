package com.example.supplychain.dto;

import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class MovementDtos {
    public record CreateRequest(
            @NotNull UUID productId,
            @NotBlank @Size(max=128) String fromLocation,
            @NotBlank @Size(max=128) String toLocation,
            @NotNull Instant movedAt
    ) {}

    public record Item(Long id, String fromLocation, String toLocation, Instant movedAt, Instant createdAt) {}

    public record PageResponse(UUID productId, long total, int page, int size, List<Item> items) {}
}
