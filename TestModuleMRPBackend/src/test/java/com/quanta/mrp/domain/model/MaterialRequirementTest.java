package com.quanta.mrp.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class MaterialRequirementTest {

    @Test
    @DisplayName("Should create MaterialRequirement with all fields")
    void shouldCreateMaterialRequirementWithAllFields() {
        // When
        MaterialRequirement material = new MaterialRequirement("Material Name", new BigDecimal("150.50"));

        // Then
        assertThat(material.material()).isEqualTo("Material Name");
        assertThat(material.required()).isEqualByComparingTo(new BigDecimal("150.50"));
    }

    @Test
    @DisplayName("Should have correct record accessors")
    void shouldHaveCorrectRecordAccessors() {
        // Given
        MaterialRequirement material = new MaterialRequirement("Test Material", new BigDecimal("75"));

        // Then
        assertThat(material.material()).isEqualTo("Test Material");
        assertThat(material.required()).isEqualByComparingTo(new BigDecimal("75"));
    }
}
