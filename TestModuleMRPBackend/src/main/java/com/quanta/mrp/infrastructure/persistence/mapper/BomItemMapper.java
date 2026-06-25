package com.quanta.mrp.infrastructure.persistence.mapper;

import com.quanta.mrp.domain.model.BomItem;
import com.quanta.mrp.infrastructure.persistence.entity.BomItemEntity;
import org.springframework.stereotype.Component;

@Component
public class BomItemMapper implements DomainMapper<BomItem, BomItemEntity> {

    @Override
    public BomItem toDomain(BomItemEntity entity) {
        if (entity == null) {
            return null;
        }
        return BomItem.reconstitute(
                entity.getId(),
                entity.getProductId(),
                entity.getMaterial(),
                entity.getQuantity(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    @Override
    public BomItemEntity toEntity(BomItem domain) {
        if (domain == null) {
            return null;
        }
        var entity = new BomItemEntity();
        entity.setId(domain.getId());
        entity.setProductId(domain.getProductId());
        entity.setMaterial(domain.getMaterial());
        entity.setQuantity(domain.getQuantity());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());
        return entity;
    }
}
