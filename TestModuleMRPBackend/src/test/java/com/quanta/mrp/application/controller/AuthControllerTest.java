package com.quanta.mrp.application.controller;

import com.quanta.mrp.application.dto.request.LoginRequest;
import com.quanta.mrp.application.dto.request.RegisterRequest;
import com.quanta.mrp.domain.exception.AuthenticationException;
import com.quanta.mrp.domain.exception.UserAlreadyExistsException;
import com.quanta.mrp.domain.model.User;
import com.quanta.mrp.domain.port.in.AuthUseCase;
import com.quanta.mrp.infrastructure.security.JwtService;
import com.quanta.mrp.infrastructure.security.RateLimitingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.http.server.reactive.MockServerHttpResponse;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthUseCase authUseCase;

    @Mock
    private JwtService jwtService;

    @Mock
    private RateLimitingService rateLimitingService;

    private AuthController authController;
    private ServerHttpResponse mockResponse;
    private ServerHttpRequest mockRequest;

    @BeforeEach
    void setUp() {
        authController = new AuthController(authUseCase, jwtService, rateLimitingService);
        mockResponse = new MockServerHttpResponse();
        mockRequest = MockServerHttpRequest.post("/api/auth/login").build();
    }

    @Test
    @DisplayName("Should register user successfully using StepVerifier")
    void shouldRegisterUserSuccessfully() {
        // Given
        RegisterRequest request = new RegisterRequest("test@example.com", "Password1", "Test User");
        User user = User.reconstitute(1L, "test@example.com", "encoded", "Test User", "USER", null, null);
        String token = "jwt.token.here";

        when(authUseCase.register(request.email(), request.password(), request.name()))
                .thenReturn(Mono.just(user));
        when(jwtService.generateToken(user.getEmail(), user.getRole(), user.getName(), user.getId()))
                .thenReturn(token);

        // When & Then
        StepVerifier.create(authController.register(request, mockResponse))
                .expectNextMatches(response -> {
                    assertThat(response.token()).isEqualTo(token);
                    assertThat(response.email()).isEqualTo("test@example.com");
                    assertThat(response.name()).isEqualTo("Test User");
                    assertThat(response.role()).isEqualTo("USER");
                    return true;
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should propagate error when user already exists using StepVerifier")
    void shouldPropagateErrorWhenUserAlreadyExists() {
        // Given
        RegisterRequest request = new RegisterRequest("existing@example.com", "Password1", "Name");
        when(authUseCase.register(anyString(), anyString(), anyString()))
                .thenReturn(Mono.error(new UserAlreadyExistsException("existing@example.com")));

        // When & Then
        StepVerifier.create(authController.register(request, mockResponse))
                .expectError(UserAlreadyExistsException.class)
                .verify();
    }

    @Test
    @DisplayName("Should login user successfully using StepVerifier")
    void shouldLoginUserSuccessfully() {
        // Given
        LoginRequest request = new LoginRequest("test@example.com", "Password1");
        User user = User.reconstitute(1L, "test@example.com", "encoded", "Test User", "USER", null, null);
        String token = "jwt.token.here";

        when(rateLimitingService.tryConsume(anyString())).thenReturn(true);
        when(authUseCase.authenticate(request.email(), request.password()))
                .thenReturn(Mono.just(user));
        when(jwtService.generateToken(user.getEmail(), user.getRole(), user.getName(), user.getId()))
                .thenReturn(token);

        // When & Then
        StepVerifier.create(authController.login(request, mockRequest, mockResponse))
                .expectNextMatches(response -> {
                    assertThat(response.token()).isEqualTo(token);
                    assertThat(response.email()).isEqualTo("test@example.com");
                    return true;
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should propagate error when credentials are invalid using StepVerifier")
    void shouldPropagateErrorWhenCredentialsInvalid() {
        // Given
        LoginRequest request = new LoginRequest("test@example.com", "wrongpassword");
        when(rateLimitingService.tryConsume(anyString())).thenReturn(true);
        when(authUseCase.authenticate(anyString(), anyString()))
                .thenReturn(Mono.error(new AuthenticationException("Credenciales inválidas")));

        // When & Then
        StepVerifier.create(authController.login(request, mockRequest, mockResponse))
                .expectError(AuthenticationException.class)
                .verify();
    }

    @Test
    @DisplayName("Should return 429 when rate limit exceeded")
    void shouldReturnTooManyRequestsWhenRateLimitExceeded() {
        // Given
        LoginRequest request = new LoginRequest("test@example.com", "Password1");
        when(rateLimitingService.tryConsume(anyString())).thenReturn(false);

        // When & Then
        StepVerifier.create(authController.login(request, mockRequest, mockResponse))
                .expectErrorMatches(throwable -> 
                    throwable.getMessage().contains("Demasiados intentos"))
                .verify();
    }
}
