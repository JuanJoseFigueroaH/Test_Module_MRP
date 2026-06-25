package com.quanta.mrp.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ProductionCalculationTest {

    @Test
    @DisplayName("Should create ProductionCalculation with all fields")
    void shouldCreateProductionCalculationWithAllFields() {
        // Given
        List<MaterialRequirement> materials = List.of(
                new MaterialRequirement("Material 1", new BigDecimal("100")),
                new MaterialRequirement("Material 2", new BigDecimal("200"))
        );

        // When
        ProductionCalculation result = new ProductionCalculation("Test Product", 50, materials);

        // Then
        assertThat(result.product()).isEqualTo("Test Product");
        assertThat(result.quantity()).isEqualTo(50);
        assertThat(result.materials()).hasSize(2);
    }

    @Test
    @DisplayName("Should have correct record accessors")
    void shouldHaveCorrectRecordAccessors() {
        // Given
        List<MaterialRequirement> materials = List.of(
                new MaterialRequirement("Material", new BigDecimal("50"))
        );
        ProductionCalculation result = new ProductionCalculation("Product", 100, materials);

        // Then
        assertThat(result.product()).isEqualTo("Product");
        assertThat(result.quantity()).isEqualTo(100);
        assertThat(result.materials()).hasSize(1);
        assertThat(result.materials().get(0).material()).isEqualTo("Material");
    }
}
