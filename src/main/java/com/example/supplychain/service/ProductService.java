package com.example.supplychain.service;

import com.example.supplychain.domain.Product;
import com.example.supplychain.dto.ProductDtos;
import com.example.supplychain.repository.ProductRepository;
import com.example.supplychain.mapper.Mapper;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;

    @Transactional
    public ProductDtos.Response register(ProductDtos.CreateRequest req) {
        if (productRepository.existsById(req.id())) {
            throw new EntityExistsException("Product already exists: " + req.id());
        }
        var product = Product.builder()
                .id(req.id())
                .type(req.type())
                .manufacturingDate(req.manufacturingDate())
                .origin(req.origin())
                .build();
        return Mapper.toDto(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public Product getOrThrow(java.util.UUID id) {
        return productRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Product not found: " + id));
    }
}

