package com.quanta.mrp.application.dto.response;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ErrorResponseTest {

    @Test
    @DisplayName("Should create ErrorResponse with of factory method")
    void shouldCreateErrorResponseWithOfMethod() {
        // When
        ErrorResponse response = ErrorResponse.of(404, "Not Found", "Resource not found", "/api/test");

        // Then
        assertThat(response.status()).isEqualTo(404);
        assertThat(response.error()).isEqualTo("Not Found");
        assertThat(response.message()).isEqualTo("Resource not found");
        assertThat(response.path()).isEqualTo("/api/test");
        assertThat(response.timestamp()).isNotNull();
    }

    @Test
    @DisplayName("Should have correct record accessors")
    void shouldHaveCorrectRecordAccessors() {
        // Given
        ErrorResponse response = ErrorResponse.of(500, "Internal Server Error", "Something went wrong", "/api/error");

        // Then
        assertThat(response.status()).isEqualTo(500);
        assertThat(response.error()).isEqualTo("Internal Server Error");
        assertThat(response.message()).isEqualTo("Something went wrong");
        assertThat(response.path()).isEqualTo("/api/error");
    }
}
