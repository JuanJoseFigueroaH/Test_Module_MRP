package com.quanta.mrp.application.dto.response;

public record AuthResponse(
        String token,
        String email,
        String name,
        String role
) {}
