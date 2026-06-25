package com.quanta.mrp.infrastructure.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", 
            "QuantaMRPSecretKeyForJWTTokenGenerationMustBeAtLeast256BitsLong2024");
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 86400000L);
    }

    @Test
    @DisplayName("Should generate valid JWT token")
    void shouldGenerateValidJwtToken() {
        // Given
        String email = "test@example.com";
        String role = "USER";
        String name = "Test User";
        Long userId = 1L;

        // When
        String token = jwtService.generateToken(email, role, name, userId);

        // Then
        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
        assertThat(token.split("\\.")).hasSize(3);
    }

    @Test
    @DisplayName("Should extract username from token")
    void shouldExtractUsernameFromToken() {
        // Given
        String email = "test@example.com";
        String token = jwtService.generateToken(email, "USER", "Test User", 1L);

        // When
        String extractedEmail = jwtService.extractUsername(token);

        // Then
        assertThat(extractedEmail).isEqualTo(email);
    }

    @Test
    @DisplayName("Should validate token successfully")
    void shouldValidateTokenSuccessfully() {
        // Given
        String email = "test@example.com";
        String token = jwtService.generateToken(email, "USER", "Test User", 1L);

        // When
        boolean isValid = jwtService.isTokenValid(token, email);

        // Then
        assertThat(isValid).isTrue();
    }

    @Test
    @DisplayName("Should return false for invalid email")
    void shouldReturnFalseForInvalidEmail() {
        // Given
        String email = "test@example.com";
        String token = jwtService.generateToken(email, "USER", "Test User", 1L);

        // When
        boolean isValid = jwtService.isTokenValid(token, "other@example.com");

        // Then
        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("Should extract role claim from token")
    void shouldExtractRoleClaimFromToken() {
        // Given
        String email = "test@example.com";
        String role = "ADMIN";
        String token = jwtService.generateToken(email, role, "Test User", 1L);

        // When
        String extractedRole = jwtService.extractClaim(token, claims -> claims.get("role", String.class));

        // Then
        assertThat(extractedRole).isEqualTo(role);
    }

    @Test
    @DisplayName("Should extract name claim from token")
    void shouldExtractNameClaimFromToken() {
        // Given
        String email = "test@example.com";
        String name = "Test User";
        String token = jwtService.generateToken(email, "USER", name, 1L);

        // When
        String extractedName = jwtService.extractClaim(token, claims -> claims.get("name", String.class));

        // Then
        assertThat(extractedName).isEqualTo(name);
    }

    @Test
    @DisplayName("Should extract userId claim from token")
    void shouldExtractUserIdClaimFromToken() {
        // Given
        String email = "test@example.com";
        Long userId = 123L;
        String token = jwtService.generateToken(email, "USER", "Test User", userId);

        // When
        Long extractedUserId = jwtService.extractUserId(token);

        // Then
        assertThat(extractedUserId).isEqualTo(userId);
    }

    @Test
    @DisplayName("Should throw exception for invalid token")
    void shouldThrowExceptionForInvalidToken() {
        // Given
        String invalidToken = "invalid.token.here";

        // When & Then
        assertThatThrownBy(() -> jwtService.extractUsername(invalidToken))
                .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("Should return false for expired token")
    void shouldReturnFalseForExpiredToken() {
        // Given
        JwtService expiredJwtService = new JwtService();
        ReflectionTestUtils.setField(expiredJwtService, "secretKey", 
            "QuantaMRPSecretKeyForJWTTokenGenerationMustBeAtLeast256BitsLong2024");
        ReflectionTestUtils.setField(expiredJwtService, "jwtExpiration", -1000L);

        String email = "test@example.com";
        String token = expiredJwtService.generateToken(email, "USER", "Test User", 1L);

        // When & Then
        assertThatThrownBy(() -> jwtService.isTokenValid(token, email))
                .isInstanceOf(Exception.class);
    }
}
