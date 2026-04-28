package com.supportflow.tickets.service;

import com.supportflow.comments.enums.CommentVisibility;
import com.supportflow.common.exception.DomainException;
import com.supportflow.common.security.AuthenticatedUser;
import com.supportflow.customers.entity.Customer;
import com.supportflow.tickets.entity.Ticket;
import com.supportflow.tickets.enums.TicketStatus;
import com.supportflow.users.enums.UserRole;
import org.springframework.stereotype.Component;

@Component
public class TicketAuthorizationService {

    public void ensureCanCreateTicket(AuthenticatedUser user, Customer customer) {
        switch (user.getRole()) {
            case ADMIN, SUPPORT_MANAGER -> {
            }
            case CUSTOMER_USER -> {
                if (user.getCustomerId() == null || !user.getCustomerId().equals(customer.getId())) {
                    throw new DomainException("ACCESS_DENIED", "Solo puedes crear tickets para tu customer.");
                }
            }
            case SUPPORT_AGENT -> throw new DomainException("ACCESS_DENIED", "Los agentes no pueden crear tickets desde este endpoint.");
        }
    }

    public void ensureCanViewTicket(Ticket ticket, AuthenticatedUser user) {
        switch (user.getRole()) {
            case ADMIN, SUPPORT_MANAGER -> {
            }
            case CUSTOMER_USER -> {
                if (user.getCustomerId() == null || !user.getCustomerId().equals(ticket.getCustomer().getId())) {
                    throw new DomainException("ACCESS_DENIED", "No puedes ver tickets de otro customer.");
                }
            }
            case SUPPORT_AGENT -> {
                if (ticket.getAssignedTo() == null || !ticket.getAssignedTo().getId().equals(user.getUserId())) {
                    throw new DomainException("ACCESS_DENIED", "Solo puedes acceder a tickets asignados a ti.");
                }
            }
        }
    }

    public void ensureAdminOrManager(AuthenticatedUser user, String message) {
        if (user.getRole() != UserRole.ADMIN && user.getRole() != UserRole.SUPPORT_MANAGER) {
            throw new DomainException("ACCESS_DENIED", message);
        }
    }

    public void ensureCanOperateAssignedTicket(Ticket ticket, AuthenticatedUser user) {
        if (user.getRole() == UserRole.ADMIN || user.getRole() == UserRole.SUPPORT_MANAGER) {
            return;
        }
        if (user.getRole() == UserRole.SUPPORT_AGENT
                && ticket.getAssignedTo() != null
                && ticket.getAssignedTo().getId().equals(user.getUserId())) {
            return;
        }
        throw new DomainException("ACCESS_DENIED", "No puedes operar un ticket que no tienes asignado.");
    }

    public void ensureCanCloseTicket(Ticket ticket, AuthenticatedUser user) {
        if (user.getRole() == UserRole.ADMIN || user.getRole() == UserRole.SUPPORT_MANAGER) {
            return;
        }
        if (user.getRole() == UserRole.CUSTOMER_USER && user.getCustomerId() != null
                && user.getCustomerId().equals(ticket.getCustomer().getId())) {
            return;
        }
        throw new DomainException("ACCESS_DENIED", "No puedes cerrar este ticket.");
    }

    public void ensureCanCancelTicket(Ticket ticket, AuthenticatedUser user) {
        if (user.getRole() == UserRole.ADMIN || user.getRole() == UserRole.SUPPORT_MANAGER) {
            return;
        }
        if (user.getRole() == UserRole.CUSTOMER_USER
                && user.getCustomerId() != null
                && user.getCustomerId().equals(ticket.getCustomer().getId())
                && ticket.getStatus() == TicketStatus.OPEN) {
            return;
        }
        throw new DomainException("ACCESS_DENIED", "No puedes cancelar este ticket.");
    }

    public void ensureCanComment(Ticket ticket, CommentVisibility visibility, AuthenticatedUser user) {
        if (ticket.getStatus() == TicketStatus.CANCELLED) {
            throw new DomainException("BUSINESS_RULE_VIOLATION", "No se puede comentar un ticket CANCELLED.");
        }

        switch (user.getRole()) {
            case ADMIN, SUPPORT_MANAGER -> {
            }
            case SUPPORT_AGENT -> {
                if (ticket.getAssignedTo() == null || !ticket.getAssignedTo().getId().equals(user.getUserId())) {
                    throw new DomainException("ACCESS_DENIED", "Solo puedes comentar tickets asignados a ti.");
                }
            }
            case CUSTOMER_USER -> {
                if (user.getCustomerId() == null || !user.getCustomerId().equals(ticket.getCustomer().getId())) {
                    throw new DomainException("ACCESS_DENIED", "Solo puedes comentar tickets de tu customer.");
                }
            }
        }
    }
}
