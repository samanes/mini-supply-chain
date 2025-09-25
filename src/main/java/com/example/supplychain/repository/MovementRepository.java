package com.example.supplychain.repository;

import com.example.supplychain.domain.Movement;
import com.example.supplychain.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MovementRepository extends JpaRepository<Movement, Long> {
    Page<Movement> findByProductOrderByMovedAtAscIdAsc(Product product, Pageable pageable);
    long countByProduct(Product product);
}

