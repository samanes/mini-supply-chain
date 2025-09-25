package com.example.supplychain.service;

import com.example.supplychain.domain.Product;
import com.example.supplychain.dto.ProductDtos;
import com.example.supplychain.repository.ProductRepository;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.*;
import org.mockito.*;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    @Mock ProductRepository productRepository;
    @InjectMocks ProductService productService;

    UUID id;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        id = UUID.randomUUID();
    }

    @Test
    @DisplayName("register() should save new product and return DTO")
    void register_success() {
        var req = new ProductDtos.CreateRequest(id, "FOOD", LocalDate.parse("2025-09-01"), "NL");
        when(productRepository.existsById(id)).thenReturn(false);
        when(productRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var res = productService.register(req);

        var captor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(id);
        assertThat(res.id()).isEqualTo(id);
    }

    @Test
    @DisplayName("register() should throw if product already exists")
    void register_duplicate() {
        var req = new ProductDtos.CreateRequest(id, "FOOD", LocalDate.now(), "NL");
        when(productRepository.existsById(id)).thenReturn(true);

        assertThatThrownBy(() -> productService.register(req))
                .isInstanceOf(EntityExistsException.class);

        verify(productRepository, never()).save(any());
    }

    @Test
    @DisplayName("getOrThrow() should return product or throw EntityNotFoundException")
    void getOrThrow_behaviour() {
        var p = Product.builder().id(id).type("ELEC").manufacturingDate(LocalDate.now()).origin("DE").build();
        when(productRepository.findById(id)).thenReturn(Optional.of(p));

        assertThat(productService.getOrThrow(id)).isSameAs(p);

        when(productRepository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> productService.getOrThrow(id))
                .isInstanceOf(EntityNotFoundException.class);
    }
}
