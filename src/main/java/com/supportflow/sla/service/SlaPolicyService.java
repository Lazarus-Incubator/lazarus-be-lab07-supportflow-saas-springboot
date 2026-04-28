package com.supportflow.sla.service;

import com.supportflow.sla.dto.SlaDeadline;
import com.supportflow.tickets.enums.TicketPriority;
import java.time.OffsetDateTime;
import org.springframework.stereotype.Service;

@Service
public class SlaPolicyService {

    public SlaDeadline calculateDeadlines(TicketPriority priority, OffsetDateTime createdAt) {
        return switch (priority) {
            case P1_CRITICAL -> new SlaDeadline(createdAt.plusMinutes(15), createdAt.plusHours(8));
            case P2_HIGH -> new SlaDeadline(createdAt.plusHours(1), createdAt.plusHours(8));
            case P3_MEDIUM -> new SlaDeadline(createdAt.plusHours(4), createdAt.plusHours(24));
            case P4_LOW -> new SlaDeadline(createdAt.plusHours(8), createdAt.plusHours(72));
        };
    }
}
