package com.quanta.mrp.infrastructure.persistence.mapper;

import com.quanta.mrp.domain.model.User;
import com.quanta.mrp.infrastructure.persistence.entity.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class UserMapperTest {

    private UserMapper userMapper;

    @BeforeEach
    void setUp() {
        userMapper = new UserMapper();
    }

    @Test
    @DisplayName("Should map User to UserEntity")
    void shouldMapUserToUserEntity() {
        // Given
        User user = User.reconstitute(1L, "test@example.com", "password", "Test User", 
                "USER", LocalDateTime.now(), LocalDateTime.now());

        // When
        UserEntity entity = userMapper.toEntity(user);

        // Then
        assertThat(entity.getId()).isEqualTo(user.getId());
        assertThat(entity.getEmail()).isEqualTo(user.getEmail());
        assertThat(entity.getPassword()).isEqualTo(user.getPassword());
        assertThat(entity.getName()).isEqualTo(user.getName());
        assertThat(entity.getRole()).isEqualTo(user.getRole());
    }

    @Test
    @DisplayName("Should map UserEntity to User")
    void shouldMapUserEntityToUser() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        UserEntity entity = new UserEntity(1L, "test@example.com", "password", "Test User", 
                "ADMIN", now, now);

        // When
        User user = userMapper.toDomain(entity);

        // Then
        assertThat(user.getId()).isEqualTo(entity.getId());
        assertThat(user.getEmail()).isEqualTo(entity.getEmail());
        assertThat(user.getPassword()).isEqualTo(entity.getPassword());
        assertThat(user.getName()).isEqualTo(entity.getName());
        assertThat(user.getRole()).isEqualTo(entity.getRole());
        assertThat(user.getCreatedAt()).isEqualTo(entity.getCreatedAt());
        assertThat(user.getUpdatedAt()).isEqualTo(entity.getUpdatedAt());
    }
}
