package com.example.supplychain.service;

import com.example.supplychain.domain.Product;
import com.example.supplychain.dto.MovementDtos;
import com.example.supplychain.repository.MovementRepository;
import com.example.supplychain.repository.ProductRepository;
import org.junit.jupiter.api.*;
import org.mockito.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import java.util.concurrent.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class MovementServiceConcurrencyUnitTest {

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
    when(productRepository.findWithLockingById(pid)).thenReturn(product);
    when(movementRepository.save(any())).thenAnswer(i -> i.getArgument(0));
  }

  @Test
  @DisplayName("logMovement() should handle concurrent submissions")
  void concurrentSubmissions() throws InterruptedException {
    int threads = 10;
    var pool = Executors.newFixedThreadPool(threads);
    var latch = new CountDownLatch(threads);

    for (int i = 0; i < threads; i++) {
      int idx = i;
      pool.submit(() -> {
        try {
          movementService.logMovement(new MovementDtos.CreateRequest(
              pid, "L"+idx, "L"+(idx+1), Instant.now().plusSeconds(idx)));
        } finally { latch.countDown(); }
      });
    }

    latch.await(5, TimeUnit.SECONDS);
    verify(movementRepository, times(threads)).save(any());
  }
}