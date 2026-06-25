package com.quanta.mrp.infrastructure.persistence.mapper;

import com.quanta.mrp.domain.model.BomItem;
import com.quanta.mrp.infrastructure.persistence.entity.BomItemEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class BomItemMapperTest {

    private BomItemMapper bomItemMapper;

    @BeforeEach
    void setUp() {
        bomItemMapper = new BomItemMapper();
    }

    @Test
    @DisplayName("Should map BomItem to BomItemEntity")
    void shouldMapBomItemToBomItemEntity() {
        // Given
        BomItem bomItem = BomItem.reconstitute(1L, 2L, "Material", new BigDecimal("10"), LocalDateTime.now(), LocalDateTime.now());

        // When
        BomItemEntity entity = bomItemMapper.toEntity(bomItem);

        // Then
        assertThat(entity.getId()).isEqualTo(bomItem.getId());
        assertThat(entity.getProductId()).isEqualTo(bomItem.getProductId());
        assertThat(entity.getMaterial()).isEqualTo(bomItem.getMaterial());
        assertThat(entity.getQuantity()).isEqualByComparingTo(bomItem.getQuantity());
    }

    @Test
    @DisplayName("Should map BomItemEntity to BomItem")
    void shouldMapBomItemEntityToBomItem() {
        // Given
        BomItemEntity entity = new BomItemEntity();
        entity.setId(1L);
        entity.setProductId(2L);
        entity.setMaterial("Material");
        entity.setQuantity(new BigDecimal("15"));

        // When
        BomItem bomItem = bomItemMapper.toDomain(entity);

        // Then
        assertThat(bomItem.getId()).isEqualTo(entity.getId());
        assertThat(bomItem.getProductId()).isEqualTo(entity.getProductId());
        assertThat(bomItem.getMaterial()).isEqualTo(entity.getMaterial());
        assertThat(bomItem.getQuantity()).isEqualByComparingTo(entity.getQuantity());
    }
}
