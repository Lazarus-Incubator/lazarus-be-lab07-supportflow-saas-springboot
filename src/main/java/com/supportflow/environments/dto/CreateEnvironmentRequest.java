package com.supportflow.environments.dto;

import com.supportflow.environments.enums.EnvironmentStatus;
import com.supportflow.environments.enums.EnvironmentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateEnvironmentRequest(
        @NotNull(message = "El customerId es obligatorio.")
        Long customerId,
        @NotNull(message = "El productId es obligatorio.")
        Long productId,
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 150, message = "El nombre no debe exceder 150 caracteres.")
        String name,
        @NotNull(message = "El tipo es obligatorio.")
        EnvironmentType type,
        @NotNull(message = "El estado es obligatorio.")
        EnvironmentStatus status,
        @Size(max = 255, message = "La URL no debe exceder 255 caracteres.")
        String externalUrl
) {
}
