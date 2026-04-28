package com.supportflow.tickets.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record WaitingCustomerRequest(
        @NotBlank(message = "El comentario público es obligatorio.")
        @Size(max = 4000, message = "El comentario no debe exceder 4000 caracteres.")
        String publicComment
) {
}
