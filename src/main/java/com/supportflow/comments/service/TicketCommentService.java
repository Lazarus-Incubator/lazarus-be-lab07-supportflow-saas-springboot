package com.supportflow.comments.service;

import com.supportflow.comments.dto.CreateTicketCommentRequest;
import com.supportflow.comments.dto.TicketCommentResponse;
import com.supportflow.comments.entity.TicketComment;
import com.supportflow.comments.enums.CommentVisibility;
import com.supportflow.comments.repository.TicketCommentRepository;
import com.supportflow.common.security.AuthenticatedUser;
import com.supportflow.common.security.CurrentUserProvider;
import com.supportflow.tickets.entity.Ticket;
import com.supportflow.tickets.service.TicketAuthorizationService;
import com.supportflow.tickets.service.TicketService;
import com.supportflow.users.entity.User;
import com.supportflow.users.enums.UserRole;
import com.supportflow.users.service.UserService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TicketCommentService {

    private final TicketCommentRepository ticketCommentRepository;
    private final TicketService ticketService;
    private final TicketAuthorizationService authorizationService;
    private final CurrentUserProvider currentUserProvider;
    private final UserService userService;

    @Transactional
    public TicketCommentResponse createComment(Long ticketId, CreateTicketCommentRequest request) {
        AuthenticatedUser currentUser = currentUserProvider.getCurrentUser();
        Ticket ticket = ticketService.getRequiredTicket(ticketId);
        authorizationService.ensureCanComment(ticket, request.visibility(), currentUser);

        User author = userService.getRequiredUser(currentUser.getUserId());
        TicketComment comment = new TicketComment();
        comment.setTicket(ticket);
        comment.setAuthor(author);
        comment.setVisibility(request.visibility());
        comment.setBody(request.body().trim());
        return toResponse(ticketCommentRepository.save(comment));
    }

    @Transactional(readOnly = true)
    public List<TicketCommentResponse> getComments(Long ticketId) {
        AuthenticatedUser currentUser = currentUserProvider.getCurrentUser();
        Ticket ticket = ticketService.getRequiredAccessibleTicket(ticketId);
        List<TicketComment> comments = ticketCommentRepository.findByTicketIdOrderByCreatedAtAsc(ticket.getId());
        return comments.stream().map(this::toResponse).toList();
    }

    private TicketCommentResponse toResponse(TicketComment comment) {
        return new TicketCommentResponse(
                comment.getId(),
                comment.getTicket().getId(),
                comment.getAuthor().getId(),
                comment.getAuthor().getFullName(),
                comment.getVisibility(),
                comment.getBody(),
                comment.getCreatedAt()
        );
    }
}
