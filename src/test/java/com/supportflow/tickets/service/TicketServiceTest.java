package com.supportflow.tickets.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.supportflow.comments.repository.TicketCommentRepository;
import com.supportflow.common.exception.DomainException;
import com.supportflow.common.security.AuthenticatedUser;
import com.supportflow.common.security.CurrentUserProvider;
import com.supportflow.customers.entity.Customer;
import com.supportflow.customers.enums.CustomerStatus;
import com.supportflow.customers.enums.SupportPlan;
import com.supportflow.customers.service.CustomerService;
import com.supportflow.environments.entity.CustomerEnvironment;
import com.supportflow.environments.enums.EnvironmentStatus;
import com.supportflow.environments.enums.EnvironmentType;
import com.supportflow.environments.service.EnvironmentService;
import com.supportflow.products.entity.Product;
import com.supportflow.products.enums.ProductStatus;
import com.supportflow.products.service.ProductService;
import com.supportflow.sla.service.SlaPolicyService;
import com.supportflow.tickets.dto.AssignTicketRequest;
import com.supportflow.tickets.dto.CreateTicketRequest;
import com.supportflow.tickets.entity.Ticket;
import com.supportflow.tickets.enums.TicketPriority;
import com.supportflow.tickets.enums.TicketStatus;
import com.supportflow.tickets.enums.TicketType;
import com.supportflow.tickets.repository.TicketRepository;
import com.supportflow.users.entity.User;
import com.supportflow.users.enums.UserRole;
import com.supportflow.users.enums.UserStatus;
import com.supportflow.users.service.UserService;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TicketServiceTest {

    private final TicketRepository ticketRepository = mock(TicketRepository.class);
    private final TicketCommentRepository ticketCommentRepository = mock(TicketCommentRepository.class);
    private final CustomerService customerService = mock(CustomerService.class);
    private final ProductService productService = mock(ProductService.class);
    private final EnvironmentService environmentService = mock(EnvironmentService.class);
    private final UserService userService = mock(UserService.class);
    private final CurrentUserProvider currentUserProvider = mock(CurrentUserProvider.class);
    private final TicketAuthorizationService authorizationService = new TicketAuthorizationService();
    private final TicketCodeGenerator ticketCodeGenerator = mock(TicketCodeGenerator.class);
    private final SlaPolicyService slaPolicyService = new SlaPolicyService();
    private final Clock clock = Clock.fixed(Instant.parse("2026-04-28T10:00:00Z"), ZoneOffset.UTC);

    private TicketService ticketService;

    @BeforeEach
    void setUp() {
        ticketService = new TicketService(
                ticketRepository,
                ticketCommentRepository,
                customerService,
                productService,
                environmentService,
                userService,
                currentUserProvider,
                authorizationService,
                ticketCodeGenerator,
                slaPolicyService,
                clock
        );
    }

    @Test
    void shouldRejectTicketCreationForInactiveEnvironment() {
        Customer customer = buildCustomer(1L, CustomerStatus.ACTIVE);
        Product product = buildProduct(1L, ProductStatus.ACTIVE);
        CustomerEnvironment environment = buildEnvironment(4L, customer, product, EnvironmentStatus.INACTIVE);

        when(currentUserProvider.getCurrentUser()).thenReturn(adminUser());
        when(customerService.getRequiredCustomer(1L)).thenReturn(customer);
        when(productService.getRequiredProduct(1L)).thenReturn(product);
        when(environmentService.getRequiredEnvironment(4L)).thenReturn(environment);
        org.mockito.Mockito.doThrow(new DomainException("ENVIRONMENT_NOT_ACTIVE", "El ambiente debe estar ACTIVE para crear tickets."))
                .when(environmentService)
                .validateEnvironmentForTicket(environment, customer, product);

        assertThatThrownBy(() -> ticketService.createTicket(new CreateTicketRequest(
                1L, 1L, 4L, "Titulo", "Descripcion", TicketType.INCIDENT, TicketPriority.P2_HIGH
        )))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", "ENVIRONMENT_NOT_ACTIVE");
    }

    @Test
    void shouldRejectAssignmentToNonSupportAgent() {
        Ticket ticket = buildTicket(TicketStatus.TRIAGED, buildCustomer(1L, CustomerStatus.ACTIVE), null);
        when(currentUserProvider.getCurrentUser()).thenReturn(managerUser());
        when(ticketRepository.findDetailedById(2L)).thenReturn(Optional.of(ticket));
        when(userService.getRequiredActiveSupportAgent(99L))
                .thenThrow(new DomainException("INVALID_ASSIGNEE_ROLE", "El usuario asignado debe tener rol SUPPORT_AGENT."));

        assertThatThrownBy(() -> ticketService.assignTicket(2L, new AssignTicketRequest(99L)))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", "INVALID_ASSIGNEE_ROLE");
    }

    @Test
    void shouldSetFirstResponseTimestampWhenAssignedTicketStarts() {
        Ticket ticket = buildTicket(TicketStatus.ASSIGNED, buildCustomer(1L, CustomerStatus.ACTIVE), buildAgent(3L));
        when(currentUserProvider.getCurrentUser()).thenReturn(agentUser(3L));
        when(ticketRepository.findDetailedById(3L)).thenReturn(Optional.of(ticket));

        ticketService.startTicket(3L);

        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.IN_PROGRESS);
        assertThat(ticket.getFirstRespondedAt()).isNotNull();
    }

    @Test
    void closedTicketShouldRejectFurtherStateChanges() {
        Ticket ticket = buildTicket(TicketStatus.CLOSED, buildCustomer(1L, CustomerStatus.ACTIVE), buildAgent(3L));
        when(currentUserProvider.getCurrentUser()).thenReturn(managerUser());
        when(ticketRepository.findDetailedById(7L)).thenReturn(Optional.of(ticket));

        assertThatThrownBy(() -> ticketService.cancelTicket(7L))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", "TICKET_ALREADY_CLOSED");
    }

    @Test
    void shouldReturnTicketWhenItExists() {
        Ticket ticket = buildTicket(TicketStatus.OPEN, buildCustomer(1L, CustomerStatus.ACTIVE), null);
        when(ticketRepository.findDetailedById(12L)).thenReturn(Optional.of(ticket));

        assertThat(ticketService.getTicket(12L).code()).isEqualTo("TCK-2026-000001");
    }

    private AuthenticatedUser adminUser() {
        return new AuthenticatedUser(1L, "admin@supportflow.com", UserRole.ADMIN, UserStatus.ACTIVE, null);
    }

    private AuthenticatedUser managerUser() {
        return new AuthenticatedUser(2L, "manager@supportflow.com", UserRole.SUPPORT_MANAGER, UserStatus.ACTIVE, null);
    }

    private AuthenticatedUser agentUser(Long agentId) {
        return new AuthenticatedUser(agentId, "agent@supportflow.com", UserRole.SUPPORT_AGENT, UserStatus.ACTIVE, null);
    }

    private Customer buildCustomer(Long id, CustomerStatus status) {
        Customer customer = new Customer();
        customer.setId(id);
        customer.setLegalName("Legal " + id);
        customer.setTradeName("Trade " + id);
        customer.setRucOrTaxId("20" + id);
        customer.setStatus(status);
        customer.setSupportPlan(SupportPlan.ENTERPRISE);
        return customer;
    }

    private Product buildProduct(Long id, ProductStatus status) {
        Product product = new Product();
        product.setId(id);
        product.setName("Product " + id);
        product.setCode("PRD_" + id);
        product.setStatus(status);
        return product;
    }

    private CustomerEnvironment buildEnvironment(Long id, Customer customer, Product product, EnvironmentStatus status) {
        CustomerEnvironment environment = new CustomerEnvironment();
        environment.setId(id);
        environment.setCustomer(customer);
        environment.setProduct(product);
        environment.setName("Env " + id);
        environment.setType(EnvironmentType.PRODUCTION);
        environment.setStatus(status);
        return environment;
    }

    private User buildAgent(Long id) {
        User user = new User();
        user.setId(id);
        user.setFullName("Agent " + id);
        user.setEmail("agent" + id + "@supportflow.com");
        user.setRole(UserRole.SUPPORT_AGENT);
        user.setStatus(UserStatus.ACTIVE);
        return user;
    }

    private Ticket buildTicket(TicketStatus status, Customer customer, User assignedAgent) {
        Product product = buildProduct(1L, ProductStatus.ACTIVE);
        User createdBy = new User();
        createdBy.setId(5L);
        createdBy.setFullName("Creator");
        createdBy.setEmail("creator@supportflow.com");
        createdBy.setRole(UserRole.CUSTOMER_USER);
        createdBy.setStatus(UserStatus.ACTIVE);
        createdBy.setCustomer(customer);

        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setCode("TCK-2026-000001");
        ticket.setCustomer(customer);
        ticket.setProduct(product);
        ticket.setCreatedBy(createdBy);
        ticket.setAssignedTo(assignedAgent);
        ticket.setTitle("Titulo");
        ticket.setDescription("Descripcion");
        ticket.setType(TicketType.INCIDENT);
        ticket.setPriority(TicketPriority.P2_HIGH);
        ticket.setStatus(status);
        return ticket;
    }
}
