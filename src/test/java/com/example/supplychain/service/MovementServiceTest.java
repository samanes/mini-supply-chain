package com.example.supplychain.service;

import com.example.supplychain.domain.Movement;
import com.example.supplychain.domain.Product;
import com.example.supplychain.dto.MovementDtos;
import com.example.supplychain.repository.MovementRepository;
import com.example.supplychain.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.*;
import org.mockito.*;
import org.springframework.data.domain.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class MovementServiceTest {

    @Mock MovementRepository movementRepository;
    @Mock ProductRepository productRepository;
    @InjectMocks MovementService movementService;

    UUID pid;
    Product product;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        pid = UUID.randomUUID();
        product = Product.builder().id(pid).type("FOOD").manufacturingDate(LocalDate.now()).origin("NL").build();
    }

    @Test
    @DisplayName("logMovement() should save movement")
    void logMovement_success() {
        when(productRepository.findWithLockingById(pid)).thenReturn(product);
        var saved = Movement.builder().id(1L).product(product).fromLocation("A").toLocation("B")
                .movedAt(Instant.parse("2025-09-18T10:00:00Z")).build();
        when(movementRepository.save(any(Movement.class))).thenReturn(saved);

        var req = new MovementDtos.CreateRequest(pid, "A", "B", Instant.parse("2025-09-18T10:00:00Z"));
        var dto = movementService.logMovement(req);

        assertThat(dto.id()).isEqualTo(1L);
        verify(movementRepository, times(1)).save(any(Movement.class));
    }

    @Test
    @DisplayName("logMovement() should throw if product not found")
    void logMovement_productMissing() {
        when(productRepository.findWithLockingById(pid)).thenReturn(null);
        var req = new MovementDtos.CreateRequest(pid, "A", "B", Instant.now());

        assertThatThrownBy(() -> movementService.logMovement(req))
                .isInstanceOf(EntityNotFoundException.class);

        verify(movementRepository, never()).save(any());
    }

    @Test
    @DisplayName("history() should return paginated history")
    void history_paginated() {
        when(productRepository.findById(pid)).thenReturn(Optional.of(product));
        var m1 = Movement.builder().id(1L).product(product).fromLocation("A").toLocation("B")
                .movedAt(Instant.parse("2025-09-18T10:00:00Z")).build();
        var m2 = Movement.builder().id(2L).product(product).fromLocation("B").toLocation("C")
                .movedAt(Instant.parse("2025-09-18T11:00:00Z")).build();
        Page<Movement> page = new PageImpl<>(List.of(m1, m2), PageRequest.of(0, 2), 2);

        when(movementRepository.findByProductOrderByMovedAtAscIdAsc(eq(product), any())).thenReturn(page);

        var res = movementService.history(pid, 0, 2);
        assertThat(res.total()).isEqualTo(2);
        assertThat(res.items()).hasSize(2);
    }

    @Test
    @DisplayName("history() should throw if product not found")
    void history_notFound() {
        when(productRepository.findById(pid)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> movementService.history(pid, 0, 10))
                .isInstanceOf(EntityNotFoundException.class);
    }
}