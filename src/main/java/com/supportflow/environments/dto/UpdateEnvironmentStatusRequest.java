package com.supportflow.environments.dto;

import com.supportflow.environments.enums.EnvironmentStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateEnvironmentStatusRequest(
        @NotNull(message = "El estado es obligatorio.")
        EnvironmentStatus status
) {
}
