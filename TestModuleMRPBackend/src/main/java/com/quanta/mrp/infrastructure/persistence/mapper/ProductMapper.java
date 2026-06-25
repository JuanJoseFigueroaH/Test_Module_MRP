package com.quanta.mrp.infrastructure.persistence.mapper;

import com.quanta.mrp.domain.model.Product;
import com.quanta.mrp.infrastructure.persistence.entity.ProductEntity;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper implements DomainMapper<Product, ProductEntity> {

    @Override
    public Product toDomain(ProductEntity entity) {
        if (entity == null) {
            return null;
        }
        return Product.reconstitute(
                entity.getId(),
                entity.getName(),
                entity.getUserId(),
                entity.getDeletedAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    @Override
    public ProductEntity toEntity(Product domain) {
        if (domain == null) {
            return null;
        }
        var entity = new ProductEntity();
        entity.setId(domain.getId());
        entity.setName(domain.getName());
        entity.setUserId(domain.getUserId());
        entity.setDeletedAt(domain.getDeletedAt());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());
        return entity;
    }
}
