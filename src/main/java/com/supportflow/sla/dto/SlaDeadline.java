package com.supportflow.sla.dto;

import java.time.OffsetDateTime;

public record SlaDeadline(
        OffsetDateTime firstResponseDueAt,
        OffsetDateTime resolutionDueAt
) {
}
