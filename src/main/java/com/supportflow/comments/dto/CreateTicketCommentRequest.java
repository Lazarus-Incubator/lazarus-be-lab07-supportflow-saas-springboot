package com.supportflow.comments.dto;

import com.supportflow.comments.enums.CommentVisibility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateTicketCommentRequest(
        @NotNull(message = "La visibilidad es obligatoria.")
        CommentVisibility visibility,
        @NotBlank(message = "El comentario es obligatorio.")
        @Size(max = 4000, message = "El comentario no debe exceder 4000 caracteres.")
        String body
) {
}
