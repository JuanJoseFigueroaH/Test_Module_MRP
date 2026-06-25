package com.quanta.mrp.infrastructure.persistence.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class BomItemEntityTest {

    @Test
    @DisplayName("Should create BomItemEntity with setters")
    void shouldCreateBomItemEntityWithSetters() {
        // Given
        BomItemEntity entity = new BomItemEntity();
        LocalDateTime now = LocalDateTime.now();

        // When
        entity.setId(1L);
        entity.setProductId(2L);
        entity.setMaterial("Test Material");
        entity.setQuantity(new BigDecimal("10.5"));
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);

        // Then
        assertThat(entity.getId()).isEqualTo(1L);
        assertThat(entity.getProductId()).isEqualTo(2L);
        assertThat(entity.getMaterial()).isEqualTo("Test Material");
        assertThat(entity.getQuantity()).isEqualByComparingTo(new BigDecimal("10.5"));
        assertThat(entity.getCreatedAt()).isEqualTo(now);
        assertThat(entity.getUpdatedAt()).isEqualTo(now);
    }

    @Test
    @DisplayName("Should have correct getters")
    void shouldHaveCorrectGetters() {
        // Given
        BomItemEntity entity = new BomItemEntity();
        entity.setId(3L);
        entity.setProductId(4L);
        entity.setMaterial("Material");
        entity.setQuantity(new BigDecimal("25"));

        // Then
        assertThat(entity.getId()).isEqualTo(3L);
        assertThat(entity.getProductId()).isEqualTo(4L);
        assertThat(entity.getMaterial()).isEqualTo("Material");
        assertThat(entity.getQuantity()).isEqualByComparingTo(new BigDecimal("25"));
    }
}
