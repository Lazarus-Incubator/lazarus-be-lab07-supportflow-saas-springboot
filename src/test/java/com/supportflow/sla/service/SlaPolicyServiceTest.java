package com.supportflow.sla.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.supportflow.tickets.enums.TicketPriority;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;

class SlaPolicyServiceTest {

    private final SlaPolicyService slaPolicyService = new SlaPolicyService();

    @Test
    void shouldCalculateDeadlinesForEachPriority() {
        OffsetDateTime base = OffsetDateTime.parse("2026-04-28T10:00:00Z");

        assertThat(slaPolicyService.calculateDeadlines(TicketPriority.P1_CRITICAL, base).firstResponseDueAt())
                .isEqualTo(base.plusMinutes(15));

        assertThat(slaPolicyService.calculateDeadlines(TicketPriority.P2_HIGH, base).firstResponseDueAt())
                .isEqualTo(base.plusHours(1));
        assertThat(slaPolicyService.calculateDeadlines(TicketPriority.P2_HIGH, base).resolutionDueAt())
                .isEqualTo(base.plusHours(8));

        assertThat(slaPolicyService.calculateDeadlines(TicketPriority.P3_MEDIUM, base).firstResponseDueAt())
                .isEqualTo(base.plusHours(4));
        assertThat(slaPolicyService.calculateDeadlines(TicketPriority.P3_MEDIUM, base).resolutionDueAt())
                .isEqualTo(base.plusHours(24));

        assertThat(slaPolicyService.calculateDeadlines(TicketPriority.P4_LOW, base).firstResponseDueAt())
                .isEqualTo(base.plusHours(8));
        assertThat(slaPolicyService.calculateDeadlines(TicketPriority.P4_LOW, base).resolutionDueAt())
                .isEqualTo(base.plusHours(72));
    }
}
