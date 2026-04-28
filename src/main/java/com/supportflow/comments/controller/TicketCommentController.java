package com.supportflow.comments.controller;

import com.supportflow.comments.dto.CreateTicketCommentRequest;
import com.supportflow.comments.dto.TicketCommentResponse;
import com.supportflow.comments.service.TicketCommentService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tickets/{ticketId}/comments")
@RequiredArgsConstructor
public class TicketCommentController {

    private final TicketCommentService ticketCommentService;

    @PostMapping
    public ResponseEntity<TicketCommentResponse> createComment(
            @PathVariable Long ticketId,
            @Valid @RequestBody CreateTicketCommentRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ticketCommentService.createComment(ticketId, request));
    }

    @GetMapping
    public ResponseEntity<List<TicketCommentResponse>> getComments(@PathVariable Long ticketId) {
        return ResponseEntity.ok(ticketCommentService.getComments(ticketId));
    }
}
