package com.quanta.mrp.infrastructure.external.dto;

public record ExternalUserDto(
    Long id,
    String name,
    String email,
    String phone
) {
}
