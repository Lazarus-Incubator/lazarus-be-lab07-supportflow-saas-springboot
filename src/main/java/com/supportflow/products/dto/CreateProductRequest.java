package com.supportflow.products.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateProductRequest(
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 150, message = "El nombre no debe exceder 150 caracteres.")
        String name,
        @NotBlank(message = "El código es obligatorio.")
        @Size(max = 50, message = "El código no debe exceder 50 caracteres.")
        String code
) {
}
