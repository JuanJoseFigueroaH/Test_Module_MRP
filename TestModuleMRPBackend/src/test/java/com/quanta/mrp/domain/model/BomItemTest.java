package com.quanta.mrp.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BomItemTest {

    @Test
    @DisplayName("Should create BOM item successfully")
    void shouldCreateBomItemSuccessfully() {
        // When
        BomItem bomItem = BomItem.create(1L, "Material", new BigDecimal("10"));

        // Then
        assertThat(bomItem.getId()).isNull();
        assertThat(bomItem.getProductId()).isEqualTo(1L);
        assertThat(bomItem.getMaterial()).isEqualTo("Material");
        assertThat(bomItem.getQuantity()).isEqualByComparingTo(new BigDecimal("10"));
    }

    @Test
    @DisplayName("Should throw exception when product id is null")
    void shouldThrowExceptionWhenProductIdIsNull() {
        assertThatThrownBy(() -> BomItem.create(null, "Material", new BigDecimal("10")))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Product ID cannot be null");
    }

    @Test
    @DisplayName("Should throw exception when material is null")
    void shouldThrowExceptionWhenMaterialIsNull() {
        assertThatThrownBy(() -> BomItem.create(1L, null, new BigDecimal("10")))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Material cannot be null");
    }

    @Test
    @DisplayName("Should throw exception when quantity is null")
    void shouldThrowExceptionWhenQuantityIsNull() {
        assertThatThrownBy(() -> BomItem.create(1L, "Material", null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("Should throw exception when quantity is zero")
    void shouldThrowExceptionWhenQuantityIsZero() {
        assertThatThrownBy(() -> BomItem.create(1L, "Material", BigDecimal.ZERO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Quantity must be greater than zero");
    }

    @Test
    @DisplayName("Should throw exception when quantity is negative")
    void shouldThrowExceptionWhenQuantityIsNegative() {
        assertThatThrownBy(() -> BomItem.create(1L, "Material", new BigDecimal("-5")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Quantity must be greater than zero");
    }

    @Test
    @DisplayName("Should reconstitute BOM item with all fields")
    void shouldReconstituteBomItemWithAllFields() {
        // Given
        LocalDateTime now = LocalDateTime.now();

        // When
        BomItem bomItem = BomItem.reconstitute(1L, 2L, "Material", new BigDecimal("15"), now, now);

        // Then
        assertThat(bomItem.getId()).isEqualTo(1L);
        assertThat(bomItem.getProductId()).isEqualTo(2L);
        assertThat(bomItem.getMaterial()).isEqualTo("Material");
        assertThat(bomItem.getQuantity()).isEqualByComparingTo(new BigDecimal("15"));
    }

    @Test
    @DisplayName("Should calculate required quantity for production")
    void shouldCalculateRequiredQuantityForProduction() {
        // Given
        BomItem bomItem = BomItem.create(1L, "Material", new BigDecimal("5"));

        // When
        BigDecimal required = bomItem.calculateRequired(10);

        // Then
        assertThat(required).isEqualByComparingTo(new BigDecimal("50"));
    }

    @Test
    @DisplayName("Should throw exception when production quantity is not positive")
    void shouldThrowExceptionWhenProductionQuantityNotPositive() {
        // Given
        BomItem bomItem = BomItem.create(1L, "Material", new BigDecimal("5"));

        // Then
        assertThatThrownBy(() -> bomItem.calculateRequired(0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Production quantity must be positive");
    }

    @Test
    @DisplayName("Should update quantity")
    void shouldUpdateQuantity() {
        // Given
        BomItem bomItem = BomItem.create(1L, "Material", new BigDecimal("5"));

        // When
        BomItem updated = bomItem.withQuantity(new BigDecimal("10"));

        // Then
        assertThat(updated.getQuantity()).isEqualByComparingTo(new BigDecimal("10"));
    }

    @Test
    @DisplayName("Should set id")
    void shouldSetId() {
        // Given
        BomItem bomItem = BomItem.create(1L, "Material", new BigDecimal("5"));

        // When
        BomItem withId = bomItem.withId(100L);

        // Then
        assertThat(withId.getId()).isEqualTo(100L);
    }
}
