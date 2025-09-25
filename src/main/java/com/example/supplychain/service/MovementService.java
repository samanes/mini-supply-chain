package com.example.supplychain.service;

import com.example.supplychain.domain.Movement;
import com.example.supplychain.domain.Product;
import com.example.supplychain.dto.MovementDtos;
import com.example.supplychain.repository.MovementRepository;
import com.example.supplychain.repository.ProductRepository;
import com.example.supplychain.mapper.Mapper;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MovementService {
    private final MovementRepository movementRepository;
    private final ProductRepository productRepository;

    /**
     * Concurrency safe movement record. Uses pessimistic lock on the Product row to serialize
     * concurrent writes for the same product and @Version for write skew protection.
     */
    @Transactional
    public MovementDtos.Item logMovement(MovementDtos.CreateRequest req) {
        Product product = productRepository.findWithLockingById(req.productId());
        if (product == null) throw new EntityNotFoundException("Product not found: " + req.productId());

        Movement mv = Movement.builder()
                .product(product)
                .fromLocation(req.fromLocation())
                .toLocation(req.toLocation())
                .movedAt(req.movedAt())
                .build();
        return Mapper.toDto(movementRepository.save(mv));
    }

    @Transactional(readOnly = true)
    public MovementDtos.PageResponse history(UUID productId, int page, int size) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + productId));
        var pageable = PageRequest.of(page, size);
        var pageRes = movementRepository.findByProductOrderByMovedAtAscIdAsc(product, pageable);
        var items = pageRes.getContent().stream().map(Mapper::toDto).toList();
        return new MovementDtos.PageResponse(productId, pageRes.getTotalElements(), page, size, items);
    }
}

