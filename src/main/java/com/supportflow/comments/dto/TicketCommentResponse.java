package com.supportflow.comments.dto;

import com.supportflow.comments.enums.CommentVisibility;
import java.time.OffsetDateTime;

public record TicketCommentResponse(
        Long id,
        Long ticketId,
        Long authorId,
        String authorName,
        CommentVisibility visibility,
        String body,
        OffsetDateTime createdAt
) {
}
