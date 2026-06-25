package com.quanta.mrp.infrastructure.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private WebFilterChain filterChain;

    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @BeforeEach
    void setUp() {
        jwtAuthenticationFilter = new JwtAuthenticationFilter(jwtService);
    }

    @Test
    @DisplayName("Should continue filter chain when no authorization header")
    void shouldContinueFilterChainWhenNoAuthorizationHeader() {
        // Given
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/test").build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        when(filterChain.filter(any())).thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(jwtAuthenticationFilter.filter(exchange, filterChain))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should continue filter chain when authorization header does not start with Bearer")
    void shouldContinueFilterChainWhenNotBearerToken() {
        // Given
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/test")
                .header(HttpHeaders.AUTHORIZATION, "Basic sometoken")
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        when(filterChain.filter(any())).thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(jwtAuthenticationFilter.filter(exchange, filterChain))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should authenticate when valid Bearer token")
    void shouldAuthenticateWhenValidBearerToken() {
        // Given
        String token = "valid.jwt.token";
        String email = "test@example.com";
        Long userId = 1L;
        
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/test")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        when(jwtService.extractUsername(token)).thenReturn(email);
        when(jwtService.isTokenValid(token, email)).thenReturn(true);
        when(jwtService.extractClaim(any(), any())).thenReturn("USER");
        when(jwtService.extractUserId(token)).thenReturn(userId);
        when(filterChain.filter(any())).thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(jwtAuthenticationFilter.filter(exchange, filterChain))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should continue without authentication when token is invalid")
    void shouldContinueWithoutAuthenticationWhenTokenInvalid() {
        // Given
        String token = "invalid.jwt.token";
        
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/test")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        when(jwtService.extractUsername(token)).thenThrow(new RuntimeException("Invalid token"));
        when(filterChain.filter(any())).thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(jwtAuthenticationFilter.filter(exchange, filterChain))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should continue without authentication when token validation fails")
    void shouldContinueWithoutAuthenticationWhenTokenValidationFails() {
        // Given
        String token = "expired.jwt.token";
        String email = "test@example.com";
        
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/test")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        when(jwtService.extractUsername(token)).thenReturn(email);
        when(jwtService.isTokenValid(token, email)).thenReturn(false);
        when(filterChain.filter(any())).thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(jwtAuthenticationFilter.filter(exchange, filterChain))
                .verifyComplete();
    }
}
