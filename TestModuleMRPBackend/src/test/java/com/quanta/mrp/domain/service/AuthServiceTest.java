package com.quanta.mrp.domain.service;

import com.quanta.mrp.domain.exception.AuthenticationException;
import com.quanta.mrp.domain.exception.UserAlreadyExistsException;
import com.quanta.mrp.domain.model.User;
import com.quanta.mrp.domain.port.out.PasswordHasher;
import com.quanta.mrp.domain.port.out.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordHasher passwordHasher;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, passwordHasher);
    }

    @Test
    @DisplayName("Should register user successfully using StepVerifier")
    void shouldRegisterUserSuccessfully() {
        // Given
        String email = "test@example.com";
        String password = "password123";
        String name = "Test User";
        String encodedPassword = "encodedPassword";

        User savedUser = User.reconstitute(1L, email, encodedPassword, name, "USER", null, null);

        when(userRepository.existsByEmail(email)).thenReturn(Mono.just(false));
        when(passwordHasher.hash(password)).thenReturn(encodedPassword);
        when(userRepository.save(any(User.class))).thenReturn(Mono.just(savedUser));

        // When & Then
        StepVerifier.create(authService.register(email, password, name))
                .expectNextMatches(user -> {
                    assertThat(user.getEmail()).isEqualTo(email);
                    assertThat(user.getName()).isEqualTo(name);
                    return true;
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should throw UserAlreadyExistsException when email exists using StepVerifier")
    void shouldThrowUserAlreadyExistsException() {
        // Given
        String email = "existing@example.com";
        when(userRepository.existsByEmail(email)).thenReturn(Mono.just(true));

        // When & Then
        StepVerifier.create(authService.register(email, "password", "Name"))
                .expectError(UserAlreadyExistsException.class)
                .verify();
    }

    @Test
    @DisplayName("Should authenticate user successfully using StepVerifier")
    void shouldAuthenticateUserSuccessfully() {
        // Given
        String email = "test@example.com";
        String password = "password123";
        String encodedPassword = "encodedPassword";

        User user = User.reconstitute(1L, email, encodedPassword, "Test User", "USER", null, null);

        when(userRepository.findByEmail(email)).thenReturn(Mono.just(user));
        when(passwordHasher.matches(password, encodedPassword)).thenReturn(true);

        // When & Then
        StepVerifier.create(authService.authenticate(email, password))
                .expectNextMatches(u -> u.getEmail().equals(email))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should throw AuthenticationException when user not found using StepVerifier")
    void shouldThrowAuthenticationExceptionWhenUserNotFound() {
        // Given
        String email = "notfound@example.com";
        when(userRepository.findByEmail(email)).thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(authService.authenticate(email, "password"))
                .expectError(AuthenticationException.class)
                .verify();
    }

    @Test
    @DisplayName("Should throw AuthenticationException when password is wrong using StepVerifier")
    void shouldThrowAuthenticationExceptionWhenPasswordWrong() {
        // Given
        String email = "test@example.com";
        String wrongPassword = "wrongPassword";
        String encodedPassword = "encodedPassword";

        User user = User.reconstitute(1L, email, encodedPassword, "Test User", "USER", null, null);

        when(userRepository.findByEmail(email)).thenReturn(Mono.just(user));
        when(passwordHasher.matches(wrongPassword, encodedPassword)).thenReturn(false);

        // When & Then
        StepVerifier.create(authService.authenticate(email, wrongPassword))
                .expectError(AuthenticationException.class)
                .verify();
    }

    @Test
    @DisplayName("Should handle email with spaces and uppercase using StepVerifier")
    void shouldHandleEmailWithSpacesAndUppercase() {
        // Given
        String email = "  TEST@EXAMPLE.COM  ";
        String normalizedEmail = "test@example.com";
        String password = "password123";
        String encodedPassword = "encodedPassword";

        User savedUser = User.reconstitute(1L, normalizedEmail, encodedPassword, "Test", "USER", null, null);

        when(userRepository.existsByEmail(normalizedEmail)).thenReturn(Mono.just(false));
        when(passwordHasher.hash(password)).thenReturn(encodedPassword);
        when(userRepository.save(any(User.class))).thenReturn(Mono.just(savedUser));

        // When & Then
        StepVerifier.create(authService.register(email, password, "Test"))
                .expectNextMatches(user -> user.getEmail().equals(normalizedEmail))
                .verifyComplete();
    }
}
