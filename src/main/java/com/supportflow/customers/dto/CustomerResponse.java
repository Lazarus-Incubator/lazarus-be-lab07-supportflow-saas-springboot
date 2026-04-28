package com.supportflow.customers.dto;

import com.supportflow.customers.enums.CustomerStatus;
import com.supportflow.customers.enums.SupportPlan;
import java.time.OffsetDateTime;

public record CustomerResponse(
        Long id,
        String legalName,
        String tradeName,
        String rucOrTaxId,
        CustomerStatus status,
        SupportPlan supportPlan,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
