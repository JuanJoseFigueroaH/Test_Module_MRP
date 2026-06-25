package com.quanta.mrp.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OperatorTest {

    @Test
    @DisplayName("Should create operator with all fields")
    void shouldCreateOperatorWithAllFields() {
        // When
        Operator operator = new Operator(1L, "John Doe", "john@example.com", "123-456-7890");

        // Then
        assertThat(operator.id()).isEqualTo(1L);
        assertThat(operator.name()).isEqualTo("John Doe");
        assertThat(operator.email()).isEqualTo("john@example.com");
        assertThat(operator.phone()).isEqualTo("123-456-7890");
    }

    @Test
    @DisplayName("Should have correct record accessors")
    void shouldHaveCorrectRecordAccessors() {
        // Given
        Operator operator = new Operator(2L, "Jane Smith", "jane@example.com", "098-765-4321");

        // Then
        assertThat(operator.id()).isEqualTo(2L);
        assertThat(operator.name()).isEqualTo("Jane Smith");
        assertThat(operator.email()).isEqualTo("jane@example.com");
        assertThat(operator.phone()).isEqualTo("098-765-4321");
    }
}
