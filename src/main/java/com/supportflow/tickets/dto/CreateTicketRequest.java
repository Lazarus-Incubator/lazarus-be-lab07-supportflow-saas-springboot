package com.supportflow.tickets.dto;

import com.supportflow.tickets.enums.TicketPriority;
import com.supportflow.tickets.enums.TicketType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateTicketRequest(
        @NotNull(message = "El customerId es obligatorio.")
        Long customerId,
        @NotNull(message = "El productId es obligatorio.")
        Long productId,
        Long environmentId,
        @NotBlank(message = "El título es obligatorio.")
        @Size(max = 180, message = "El título no debe exceder 180 caracteres.")
        String title,
        @NotBlank(message = "La descripción es obligatoria.")
        @Size(max = 4000, message = "La descripción no debe exceder 4000 caracteres.")
        String description,
        @NotNull(message = "El tipo es obligatorio.")
        TicketType type,
        @NotNull(message = "La prioridad es obligatoria.")
        TicketPriority priority
) {
}
