package com.supportflow.products.dto;

import com.supportflow.products.enums.ProductStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateProductStatusRequest(
        @NotNull(message = "El estado es obligatorio.")
        ProductStatus status
) {
}
