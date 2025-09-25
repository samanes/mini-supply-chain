package com.example.supplychain.web;

import com.example.supplychain.dto.MovementDtos;
import com.example.supplychain.service.MovementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/movements")
@Tag(name = "Movements")
@RequiredArgsConstructor
public class MovementController {
    private final MovementService movementService;

    @PostMapping
    @Operation(summary = "Log a movement for a product")
    public MovementDtos.Item create(@RequestBody @Valid MovementDtos.CreateRequest req) {
        return movementService.logMovement(req);
    }

    @GetMapping("/{productId}")
    @Operation(summary = "Get chronological history for a product")
    public MovementDtos.PageResponse history(
            @PathVariable UUID productId,
            @Parameter(description = "0-based page") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "page size") @RequestParam(defaultValue = "20") int size) {
        return movementService.history(productId, page, size);
    }
}

