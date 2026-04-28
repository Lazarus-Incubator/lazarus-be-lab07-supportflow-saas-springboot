package com.supportflow.tickets.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResolveTicketRequest(
        @NotBlank(message = "El comentario público de resolución es obligatorio.")
        @Size(max = 4000, message = "El comentario no debe exceder 4000 caracteres.")
        String publicComment
) {
}
