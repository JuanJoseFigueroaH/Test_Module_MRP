package com.quanta.mrp.application.dto.response;

import com.quanta.mrp.domain.model.Product;

import java.time.LocalDateTime;

public record ProductResponse(
    Long id,
    String name,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static ProductResponse fromDomain(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
