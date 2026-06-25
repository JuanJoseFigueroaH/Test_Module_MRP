package com.quanta.mrp.application.dto.response;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AuthResponseTest {

    @Test
    @DisplayName("Should create AuthResponse with all fields")
    void shouldCreateAuthResponseWithAllFields() {
        // When
        AuthResponse response = new AuthResponse("jwt.token.here", "test@example.com", "Test User", "USER");

        // Then
        assertThat(response.token()).isEqualTo("jwt.token.here");
        assertThat(response.email()).isEqualTo("test@example.com");
        assertThat(response.name()).isEqualTo("Test User");
        assertThat(response.role()).isEqualTo("USER");
    }

    @Test
    @DisplayName("Should have correct record accessors")
    void shouldHaveCorrectRecordAccessors() {
        // Given
        AuthResponse response = new AuthResponse("token", "email@test.com", "Name", "ADMIN");

        // Then
        assertThat(response.token()).isEqualTo("token");
        assertThat(response.email()).isEqualTo("email@test.com");
        assertThat(response.name()).isEqualTo("Name");
        assertThat(response.role()).isEqualTo("ADMIN");
    }
}
