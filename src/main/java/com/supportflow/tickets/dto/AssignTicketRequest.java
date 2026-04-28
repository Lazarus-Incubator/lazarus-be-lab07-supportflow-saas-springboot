package com.supportflow.tickets.dto;

import jakarta.validation.constraints.NotNull;

public record AssignTicketRequest(
        @NotNull(message = "El assigneeUserId es obligatorio.")
        Long assigneeUserId
) {
}
