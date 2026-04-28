package com.supportflow.tickets.dto;

import com.supportflow.tickets.enums.TicketPriority;
import com.supportflow.tickets.enums.TicketStatus;
import com.supportflow.tickets.enums.TicketType;
import java.time.OffsetDateTime;

public record TicketResponse(
        Long id,
        String code,
        Long customerId,
        String customerTradeName,
        Long productId,
        String productName,
        Long environmentId,
        String environmentName,
        Long createdById,
        String createdByName,
        Long assignedToId,
        String assignedToName,
        String title,
        String description,
        TicketType type,
        TicketPriority priority,
        TicketStatus status,
        OffsetDateTime firstResponseDueAt,
        OffsetDateTime resolutionDueAt,
        OffsetDateTime firstRespondedAt,
        OffsetDateTime resolvedAt,
        OffsetDateTime closedAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
