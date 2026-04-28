package com.supportflow.tickets.dto;

import com.supportflow.tickets.enums.TicketPriority;
import com.supportflow.tickets.enums.TicketType;
import jakarta.validation.constraints.Size;

public record TriageTicketRequest(
        TicketPriority priority,
        TicketType type,
        @Size(max = 4000, message = "La nota interna no debe exceder 4000 caracteres.")
        String internalNote
) {
}
