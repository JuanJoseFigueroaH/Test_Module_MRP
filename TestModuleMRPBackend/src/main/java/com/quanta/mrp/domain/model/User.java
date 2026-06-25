package com.quanta.mrp.domain.model;

import java.time.LocalDateTime;

public class User {
    
    private Long id;
    private String email;
    private String password;
    private String name;
    private String role;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private User(Long id, String email, String password, String name, String role, 
                 LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.name = name;
        this.role = role;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static User create(String email, String password, String name) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        return new User(null, email.toLowerCase().trim(), password, name.trim(), "USER", 
                       LocalDateTime.now(), LocalDateTime.now());
    }

    public static User reconstitute(Long id, String email, String password, String name, 
                                    String role, LocalDateTime createdAt, LocalDateTime updatedAt) {
        return new User(id, email, password, name, role, createdAt, updatedAt);
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getName() {
        return name;
    }

    public String getRole() {
        return role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
