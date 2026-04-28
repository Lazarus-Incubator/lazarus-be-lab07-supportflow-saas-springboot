package com.supportflow.tickets.service;

import com.supportflow.comments.entity.TicketComment;
import com.supportflow.comments.enums.CommentVisibility;
import com.supportflow.comments.repository.TicketCommentRepository;
import com.supportflow.common.exception.DomainException;
import com.supportflow.common.exception.NotFoundException;
import com.supportflow.common.security.AuthenticatedUser;
import com.supportflow.common.security.CurrentUserProvider;
import com.supportflow.customers.entity.Customer;
import com.supportflow.customers.service.CustomerService;
import com.supportflow.environments.entity.CustomerEnvironment;
import com.supportflow.environments.service.EnvironmentService;
import com.supportflow.products.entity.Product;
import com.supportflow.products.service.ProductService;
import com.supportflow.sla.dto.SlaDeadline;
import com.supportflow.sla.service.SlaPolicyService;
import com.supportflow.tickets.dto.AssignTicketRequest;
import com.supportflow.tickets.dto.CreateTicketRequest;
import com.supportflow.tickets.dto.ResolveTicketRequest;
import com.supportflow.tickets.dto.TicketResponse;
import com.supportflow.tickets.dto.TriageTicketRequest;
import com.supportflow.tickets.dto.WaitingCustomerRequest;
import com.supportflow.tickets.entity.Ticket;
import com.supportflow.tickets.enums.TicketStatus;
import com.supportflow.tickets.repository.TicketRepository;
import com.supportflow.users.entity.User;
import com.supportflow.users.service.UserService;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final TicketCommentRepository ticketCommentRepository;
    private final CustomerService customerService;
    private final ProductService productService;
    private final EnvironmentService environmentService;
    private final UserService userService;
    private final CurrentUserProvider currentUserProvider;
    private final TicketAuthorizationService authorizationService;
    private final TicketCodeGenerator ticketCodeGenerator;
    private final SlaPolicyService slaPolicyService;
    private final Clock clock;

    @Transactional
    public TicketResponse createTicket(CreateTicketRequest request) {
        AuthenticatedUser currentUser = currentUserProvider.getCurrentUser();
        Customer customer = customerService.getRequiredCustomer(request.customerId());
        Product product = productService.getRequiredProduct(request.productId());

        authorizationService.ensureCanCreateTicket(currentUser, customer);
        CustomerEnvironment environment = null;
        if (request.environmentId() != null) {
            environment = environmentService.getRequiredEnvironment(request.environmentId());
            environmentService.validateEnvironmentForTicket(environment, customer, product);
        } else {
            customerService.ensureCustomerIsActive(customer);
        }

        User createdBy = userService.getRequiredUser(currentUser.getUserId());
        OffsetDateTime now = OffsetDateTime.now(clock);
        SlaDeadline slaDeadline = slaPolicyService.calculateDeadlines(request.priority(), now);

        Ticket ticket = new Ticket();
        ticket.setCode(ticketCodeGenerator.nextCode());
        ticket.setCustomer(customer);
        ticket.setProduct(product);
        ticket.setEnvironment(environment);
        ticket.setCreatedBy(createdBy);
        ticket.setAssignedTo(null);
        ticket.setTitle(request.title().trim());
        ticket.setDescription(request.description().trim());
        ticket.setType(request.type());
        ticket.setPriority(request.priority());
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setFirstResponseDueAt(slaDeadline.firstResponseDueAt());
        ticket.setResolutionDueAt(slaDeadline.resolutionDueAt());

        return toResponse(ticketRepository.save(ticket));
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> getTickets(
            TicketStatus status,
            com.supportflow.tickets.enums.TicketPriority priority,
            Long customerId,
            Long assignedToId,
            com.supportflow.tickets.enums.TicketType type
    ) {
        AuthenticatedUser user = currentUserProvider.getCurrentUser();
        Specification<Ticket> specification = Specification.allOf(
                TicketSpecifications.visibleTo(user),
                TicketSpecifications.byStatus(status),
                TicketSpecifications.byPriority(priority),
                TicketSpecifications.byCustomerId(customerId),
                TicketSpecifications.byAssignedToId(assignedToId),
                TicketSpecifications.byType(type)
        );
        return ticketRepository.findAll(specification, Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TicketResponse getTicket(Long ticketId) {
        Ticket ticket = getRequiredTicket(ticketId);
        return toResponse(ticket);
    }

    @Transactional
    public TicketResponse triageTicket(Long ticketId, TriageTicketRequest request) {
        AuthenticatedUser user = currentUserProvider.getCurrentUser();
        authorizationService.ensureAdminOrManager(user, "No tienes permisos para triage de tickets.");
        Ticket ticket = getRequiredTicket(ticketId);
        ensureStatus(ticket, TicketStatus.OPEN, "INVALID_TICKET_STATUS", "Solo se puede triagear un ticket OPEN.");
        if (request.priority() != null) {
            ticket.setPriority(request.priority());
            ticket.setFirstResponseDueAt(slaPolicyService.calculateDeadlines(ticket.getPriority(), ticket.getCreatedAt()).firstResponseDueAt());
            ticket.setResolutionDueAt(slaPolicyService.calculateDeadlines(ticket.getPriority(), ticket.getCreatedAt()).resolutionDueAt());
        }
        if (request.type() != null) {
            ticket.setType(request.type());
        }
        ticket.setStatus(TicketStatus.TRIAGED);
        if (request.internalNote() != null && !request.internalNote().isBlank()) {
            createSystemComment(ticket, userService.getRequiredUser(user.getUserId()), CommentVisibility.INTERNAL, request.internalNote());
        }
        return toResponse(ticket);
    }

    @Transactional
    public TicketResponse assignTicket(Long ticketId, AssignTicketRequest request) {
        AuthenticatedUser user = currentUserProvider.getCurrentUser();
        authorizationService.ensureAdminOrManager(user, "No tienes permisos para asignar tickets.");
        Ticket ticket = getRequiredTicket(ticketId);
        ensureStatus(ticket, TicketStatus.TRIAGED, "INVALID_TICKET_STATUS", "Solo se puede asignar un ticket TRIAGED.");
        User assignee = userService.getRequiredActiveSupportAgent(request.assigneeUserId());
        ticket.setAssignedTo(assignee);
        ticket.setStatus(TicketStatus.ASSIGNED);
        return toResponse(ticket);
    }

    @Transactional
    public TicketResponse startTicket(Long ticketId) {
        Ticket ticket = getRequiredTicket(ticketId);
        AuthenticatedUser currentUser = currentUserProvider.getCurrentUser();
        if (currentUser.getRole() != com.supportflow.users.enums.UserRole.SUPPORT_AGENT) {
            authorizationService.ensureCanOperateAssignedTicket(ticket, currentUser);
        }
        if (ticket.getStatus() != TicketStatus.ASSIGNED
                && ticket.getStatus() != TicketStatus.TRIAGED
                && ticket.getStatus() != TicketStatus.CLOSED) {
            throw new DomainException("INVALID_TICKET_STATUS", "Solo se puede iniciar un ticket ASSIGNED.");
        }
        ticket.setStatus(TicketStatus.IN_PROGRESS);
        if (ticket.getFirstRespondedAt() == null) {
            ticket.setFirstRespondedAt(OffsetDateTime.now(clock));
        }
        return toResponse(ticket);
    }

    @Transactional
    public TicketResponse moveToWaitingCustomer(Long ticketId, WaitingCustomerRequest request) {
        Ticket ticket = getRequiredTicket(ticketId);
        AuthenticatedUser user = currentUserProvider.getCurrentUser();
        authorizationService.ensureCanOperateAssignedTicket(ticket, user);
        ensureStatus(ticket, TicketStatus.IN_PROGRESS, "INVALID_TICKET_STATUS", "Solo se puede pasar a espera desde IN_PROGRESS.");
        ticket.setStatus(TicketStatus.WAITING_CUSTOMER);
        createSystemComment(ticket, userService.getRequiredUser(user.getUserId()), CommentVisibility.PUBLIC, request.publicComment());
        return toResponse(ticket);
    }

    @Transactional
    public TicketResponse resolveTicket(Long ticketId, ResolveTicketRequest request) {
        Ticket ticket = getRequiredTicket(ticketId);
        AuthenticatedUser user = currentUserProvider.getCurrentUser();
        authorizationService.ensureCanOperateAssignedTicket(ticket, user);
        ensureStatus(ticket, TicketStatus.IN_PROGRESS, "INVALID_TICKET_STATUS", "Solo se puede resolver un ticket desde IN_PROGRESS.");
        ticket.setStatus(TicketStatus.RESOLVED);
        ticket.setResolvedAt(OffsetDateTime.now(clock));
        createSystemComment(ticket, userService.getRequiredUser(user.getUserId()), CommentVisibility.PUBLIC, request.publicComment());
        return toResponse(ticket);
    }

    @Transactional
    public TicketResponse closeTicket(Long ticketId) {
        Ticket ticket = getRequiredTicket(ticketId);
        authorizationService.ensureCanCloseTicket(ticket, currentUserProvider.getCurrentUser());
        ensureStatus(ticket, TicketStatus.RESOLVED, "INVALID_TICKET_STATUS", "Solo se puede cerrar un ticket RESOLVED.");
        ticket.setStatus(TicketStatus.CLOSED);
        ticket.setClosedAt(OffsetDateTime.now(clock));
        return toResponse(ticket);
    }

    @Transactional
    public TicketResponse cancelTicket(Long ticketId) {
        Ticket ticket = getRequiredTicket(ticketId);
        authorizationService.ensureCanCancelTicket(ticket, currentUserProvider.getCurrentUser());
        if (ticket.getStatus() == TicketStatus.CLOSED) {
            throw new DomainException("TICKET_ALREADY_CLOSED", "No se puede cancelar un ticket CLOSED.");
        }
        if (ticket.getStatus() == TicketStatus.CANCELLED) {
            throw new DomainException("INVALID_TICKET_STATUS", "El ticket ya está CANCELLED.");
        }
        ticket.setStatus(TicketStatus.CANCELLED);
        return toResponse(ticket);
    }

    @Transactional(readOnly = true)
    public Ticket getRequiredAccessibleTicket(Long ticketId) {
        Ticket ticket = getRequiredTicket(ticketId);
        authorizationService.ensureCanViewTicket(ticket, currentUserProvider.getCurrentUser());
        return ticket;
    }

    @Transactional(readOnly = true)
    public Ticket getRequiredTicket(Long ticketId) {
        return ticketRepository.findDetailedById(ticketId)
                .orElseThrow(() -> new NotFoundException("No se encontró el ticket con id " + ticketId + "."));
    }

    private void ensureStatus(Ticket ticket, TicketStatus expectedStatus, String code, String message) {
        if (ticket.getStatus() != expectedStatus) {
            throw new DomainException(code, message);
        }
    }

    private void createSystemComment(Ticket ticket, User author, CommentVisibility visibility, String body) {
        TicketComment comment = new TicketComment();
        comment.setTicket(ticket);
        comment.setAuthor(author);
        comment.setVisibility(visibility);
        comment.setBody(body.trim());
        ticketCommentRepository.save(comment);
    }

    private TicketResponse toResponse(Ticket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getCode(),
                ticket.getCustomer().getId(),
                ticket.getCustomer().getTradeName(),
                ticket.getProduct().getId(),
                ticket.getProduct().getName(),
                ticket.getEnvironment() != null ? ticket.getEnvironment().getId() : null,
                ticket.getEnvironment() != null ? ticket.getEnvironment().getName() : null,
                ticket.getCreatedBy().getId(),
                ticket.getCreatedBy().getFullName(),
                ticket.getAssignedTo() != null ? ticket.getAssignedTo().getId() : null,
                ticket.getAssignedTo() != null ? ticket.getAssignedTo().getFullName() : null,
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getType(),
                ticket.getPriority(),
                ticket.getStatus(),
                ticket.getFirstResponseDueAt(),
                ticket.getResolutionDueAt(),
                ticket.getFirstRespondedAt(),
                ticket.getResolvedAt(),
                ticket.getClosedAt(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt()
        );
    }
}
