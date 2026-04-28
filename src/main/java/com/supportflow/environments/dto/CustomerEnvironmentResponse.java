package com.supportflow.environments.dto;

import com.supportflow.environments.enums.EnvironmentStatus;
import com.supportflow.environments.enums.EnvironmentType;
import java.time.OffsetDateTime;

public record CustomerEnvironmentResponse(
        Long id,
        Long customerId,
        String customerTradeName,
        Long productId,
        String productName,
        String name,
        EnvironmentType type,
        EnvironmentStatus status,
        String externalUrl,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
