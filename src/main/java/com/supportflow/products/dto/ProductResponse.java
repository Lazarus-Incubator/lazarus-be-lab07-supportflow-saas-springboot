package com.supportflow.products.dto;

import com.supportflow.products.enums.ProductStatus;
import java.time.OffsetDateTime;

public record ProductResponse(
        Long id,
        String name,
        String code,
        ProductStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
