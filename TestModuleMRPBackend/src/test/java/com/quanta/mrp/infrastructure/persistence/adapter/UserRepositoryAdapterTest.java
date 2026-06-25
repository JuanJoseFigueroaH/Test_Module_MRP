package com.quanta.mrp.infrastructure.persistence.adapter;

import com.quanta.mrp.domain.model.User;
import com.quanta.mrp.infrastructure.persistence.entity.UserEntity;
import com.quanta.mrp.infrastructure.persistence.mapper.UserMapper;
import com.quanta.mrp.infrastructure.persistence.repository.R2dbcUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserRepositoryAdapterTest {

    @Mock
    private R2dbcUserRepository r2dbcUserRepository;

    @Mock
    private UserMapper userMapper;

    private UserRepositoryAdapter userRepositoryAdapter;

    @BeforeEach
    void setUp() {
        userRepositoryAdapter = new UserRepositoryAdapter(r2dbcUserRepository, userMapper);
    }

    @Test
    @DisplayName("Should save user successfully using StepVerifier")
    void shouldSaveUserSuccessfully() {
        // Given
        User user = User.create("test@example.com", "password", "Test User");
        UserEntity entity = new UserEntity(1L, "test@example.com", "password", "Test User", 
                "USER", LocalDateTime.now(), LocalDateTime.now());
        User savedUser = User.reconstitute(1L, "test@example.com", "password", "Test User", 
                "USER", LocalDateTime.now(), LocalDateTime.now());

        when(userMapper.toEntity(any(User.class))).thenReturn(entity);
        when(r2dbcUserRepository.save(any(UserEntity.class))).thenReturn(Mono.just(entity));
        when(userMapper.toDomain(any(UserEntity.class))).thenReturn(savedUser);

        // When & Then
        StepVerifier.create(userRepositoryAdapter.save(user))
                .expectNextMatches(u -> u.getId() != null && u.getEmail().equals("test@example.com"))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should find user by email using StepVerifier")
    void shouldFindUserByEmail() {
        // Given
        String email = "test@example.com";
        UserEntity entity = new UserEntity(1L, email, "password", "Test User", 
                "USER", LocalDateTime.now(), LocalDateTime.now());
        User user = User.reconstitute(1L, email, "password", "Test User", 
                "USER", LocalDateTime.now(), LocalDateTime.now());

        when(r2dbcUserRepository.findByEmail(email)).thenReturn(Mono.just(entity));
        when(userMapper.toDomain(entity)).thenReturn(user);

        // When & Then
        StepVerifier.create(userRepositoryAdapter.findByEmail(email))
                .expectNextMatches(u -> u.getEmail().equals(email))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should return empty when user not found using StepVerifier")
    void shouldReturnEmptyWhenUserNotFound() {
        // Given
        String email = "notfound@example.com";
        when(r2dbcUserRepository.findByEmail(email)).thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(userRepositoryAdapter.findByEmail(email))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should check if email exists using StepVerifier")
    void shouldCheckIfEmailExists() {
        // Given
        String email = "test@example.com";
        when(r2dbcUserRepository.existsByEmail(email)).thenReturn(Mono.just(true));

        // When & Then
        StepVerifier.create(userRepositoryAdapter.existsByEmail(email))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    @DisplayName("Should return false when email does not exist using StepVerifier")
    void shouldReturnFalseWhenEmailDoesNotExist() {
        // Given
        String email = "notfound@example.com";
        when(r2dbcUserRepository.existsByEmail(email)).thenReturn(Mono.just(false));

        // When & Then
        StepVerifier.create(userRepositoryAdapter.existsByEmail(email))
                .expectNext(false)
                .verifyComplete();
    }
}
