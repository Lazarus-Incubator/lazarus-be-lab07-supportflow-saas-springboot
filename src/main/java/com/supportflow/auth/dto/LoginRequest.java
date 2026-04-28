package com.supportflow.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @Email(message = "Debe ser un correo electrónico válido.")
        @NotBlank(message = "El email es obligatorio.")
        String email,
        @NotBlank(message = "La contraseña es obligatoria.")
        String password
) {
}
