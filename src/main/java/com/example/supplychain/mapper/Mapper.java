package com.example.supplychain.mapper;

import com.example.supplychain.domain.Movement;
import com.example.supplychain.domain.Product;
import com.example.supplychain.dto.MovementDtos;
import com.example.supplychain.dto.ProductDtos;

public final class Mapper {
    private Mapper() {}

    public static ProductDtos.Response toDto(Product p) {
        return new ProductDtos.Response(p.getId(), p.getType(), p.getManufacturingDate(), p.getOrigin());
    }

    public static MovementDtos.Item toDto(Movement m) {
        return new MovementDtos.Item(m.getId(), m.getFromLocation(), m.getToLocation(), m.getMovedAt(), m.getCreatedAt());
    }
}

