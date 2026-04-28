package com.supportflow.comments.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.supportflow.comments.dto.CreateTicketCommentRequest;
import com.supportflow.comments.dto.TicketCommentResponse;
import com.supportflow.comments.entity.TicketComment;
import com.supportflow.comments.enums.CommentVisibility;
import com.supportflow.comments.repository.TicketCommentRepository;
import com.supportflow.common.exception.DomainException;
import com.supportflow.common.security.AuthenticatedUser;
import com.supportflow.common.security.CurrentUserProvider;
import com.supportflow.customers.entity.Customer;
import com.supportflow.customers.enums.CustomerStatus;
import com.supportflow.customers.enums.SupportPlan;
import com.supportflow.tickets.entity.Ticket;
import com.supportflow.tickets.enums.TicketPriority;
import com.supportflow.tickets.enums.TicketStatus;
import com.supportflow.tickets.enums.TicketType;
import com.supportflow.tickets.service.TicketAuthorizationService;
import com.supportflow.tickets.service.TicketService;
import com.supportflow.users.entity.User;
import com.supportflow.users.enums.UserRole;
import com.supportflow.users.enums.UserStatus;
import com.supportflow.users.service.UserService;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;

class TicketCommentServiceTest {

    private final TicketCommentRepository ticketCommentRepository = mock(TicketCommentRepository.class);
    private final TicketService ticketService = mock(TicketService.class);
    private final CurrentUserProvider currentUserProvider = mock(CurrentUserProvider.class);
    private final UserService userService = mock(UserService.class);
    private final TicketCommentService ticketCommentService = new TicketCommentService(
            ticketCommentRepository,
            ticketService,
            new TicketAuthorizationService(),
            currentUserProvider,
            userService
    );

    @Test
    void customerUserCanCreatePublicCommentOnOwnTicket() {
        Ticket ticket = buildTicket(TicketStatus.OPEN, 1L);
        User author = buildUser(5L, "Carla ACME", UserRole.CUSTOMER_USER);
        when(ticketService.getRequiredTicket(1L)).thenReturn(ticket);
        when(currentUserProvider.getCurrentUser()).thenReturn(new AuthenticatedUser(
                5L, "cliente.acme@acme.com", UserRole.CUSTOMER_USER, UserStatus.ACTIVE, 1L
        ));
        when(userService.getRequiredUser(5L)).thenReturn(author);
        when(ticketCommentRepository.save(org.mockito.ArgumentMatchers.any(TicketComment.class)))
                .thenAnswer(invocation -> {
                    TicketComment comment = invocation.getArgument(0);
                    comment.setId(99L);
                    comment.setCreatedAt(OffsetDateTime.parse("2026-04-28T10:00:00Z"));
                    return comment;
                });

        TicketCommentResponse response = ticketCommentService.createComment(
                1L,
                new CreateTicketCommentRequest(CommentVisibility.PUBLIC, "Comentario visible para el cliente")
        );

        assertThat(response.visibility()).isEqualTo(CommentVisibility.PUBLIC);
        assertThat(response.authorId()).isEqualTo(5L);
    }

    @Test
    void cancelledTicketShouldRejectNewComments() {
        Ticket ticket = buildTicket(TicketStatus.CANCELLED, 1L);
        when(ticketService.getRequiredTicket(7L)).thenReturn(ticket);
        when(currentUserProvider.getCurrentUser()).thenReturn(new AuthenticatedUser(
                2L, "manager@supportflow.com", UserRole.SUPPORT_MANAGER, UserStatus.ACTIVE, null
        ));

        assertThatThrownBy(() -> ticketCommentService.createComment(
                7L,
                new CreateTicketCommentRequest(CommentVisibility.PUBLIC, "Intento de comentario")
        ))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", "BUSINESS_RULE_VIOLATION");
    }

    private Ticket buildTicket(TicketStatus status, Long customerId) {
        Customer customer = new Customer();
        customer.setId(customerId);
        customer.setLegalName("Customer " + customerId);
        customer.setTradeName("Customer " + customerId);
        customer.setRucOrTaxId("20" + customerId);
        customer.setStatus(CustomerStatus.ACTIVE);
        customer.setSupportPlan(SupportPlan.BUSINESS);

        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setCode("TCK-2026-000001");
        ticket.setCustomer(customer);
        ticket.setTitle("Ticket test");
        ticket.setDescription("Descripcion");
        ticket.setType(TicketType.INCIDENT);
        ticket.setPriority(TicketPriority.P2_HIGH);
        ticket.setStatus(status);
        return ticket;
    }

    private User buildUser(Long id, String name, UserRole role) {
        User user = new User();
        user.setId(id);
        user.setFullName(name);
        user.setEmail(name.toLowerCase().replace(" ", ".") + "@example.com");
        user.setRole(role);
        user.setStatus(UserStatus.ACTIVE);
        return user;
    }
}
