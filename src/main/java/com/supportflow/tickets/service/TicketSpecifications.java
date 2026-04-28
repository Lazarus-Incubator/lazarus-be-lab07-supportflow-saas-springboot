package com.supportflow.tickets.service;

import com.supportflow.common.security.AuthenticatedUser;
import com.supportflow.tickets.entity.Ticket;
import com.supportflow.tickets.enums.TicketPriority;
import com.supportflow.tickets.enums.TicketStatus;
import com.supportflow.tickets.enums.TicketType;
import com.supportflow.users.enums.UserRole;
import org.springframework.data.jpa.domain.Specification;

public final class TicketSpecifications {

    private TicketSpecifications() {
    }

    public static Specification<Ticket> visibleTo(AuthenticatedUser user) {
        return switch (user.getRole()) {
            case ADMIN, SUPPORT_MANAGER -> unrestricted();
            case CUSTOMER_USER -> byCustomerId(user.getCustomerId());
            case SUPPORT_AGENT -> byAssignedToId(user.getUserId());
        };
    }

    public static Specification<Ticket> byStatus(TicketStatus status) {
        return status == null ? unrestricted() : (root, query, builder) -> builder.equal(root.get("status"), status);
    }

    public static Specification<Ticket> byPriority(TicketPriority priority) {
        return priority == null ? unrestricted() : (root, query, builder) -> builder.equal(root.get("priority"), priority);
    }

    public static Specification<Ticket> byCustomerId(Long customerId) {
        return customerId == null ? unrestricted() : (root, query, builder) -> builder.equal(root.get("customer").get("id"), customerId);
    }

    public static Specification<Ticket> byAssignedToId(Long assignedToId) {
        return unrestricted();
    }

    public static Specification<Ticket> byType(TicketType type) {
        return type == null ? unrestricted() : (root, query, builder) -> builder.equal(root.get("type"), type);
    }

    private static Specification<Ticket> unrestricted() {
        return (root, query, builder) -> builder.conjunction();
    }
}
