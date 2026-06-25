package com.quanta.mrp.application.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record RegisterRequest(
        @NotBlank(message = "El email es requerido")
        @Email(message = "Email inválido")
        String email,
        
        @NotBlank(message = "La contraseña es requerida")
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$", 
                 message = "La contraseña debe tener al menos 8 caracteres, una mayúscula, una minúscula y un número")
        String password,
        
        @NotBlank(message = "El nombre es requerido")
        String name
) {}
