package com.supportflow.tickets.controller;

import com.supportflow.common.exception.DomainException;
import com.supportflow.tickets.dto.AssignTicketRequest;
import com.supportflow.tickets.dto.CreateTicketRequest;
import com.supportflow.tickets.dto.ResolveTicketRequest;
import com.supportflow.tickets.dto.TicketResponse;
import com.supportflow.tickets.dto.TriageTicketRequest;
import com.supportflow.tickets.dto.WaitingCustomerRequest;
import com.supportflow.tickets.enums.TicketPriority;
import com.supportflow.tickets.enums.TicketStatus;
import com.supportflow.tickets.enums.TicketType;
import com.supportflow.tickets.service.TicketService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @PostMapping
    public ResponseEntity<TicketResponse> createTicket(@Valid @RequestBody CreateTicketRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ticketService.createTicket(request));
    }

    @GetMapping
    public ResponseEntity<List<TicketResponse>> getTickets(
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) TicketPriority priority,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long assignedToId,
            @RequestParam(required = false) TicketType type
    ) {
        return ResponseEntity.ok(ticketService.getTickets(status, priority, customerId, assignedToId, type));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketResponse> getTicket(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.getTicket(id));
    }

    @PatchMapping("/{id}/triage")
    public ResponseEntity<TicketResponse> triageTicket(@PathVariable Long id, @RequestBody TriageTicketRequest request) {
        return ResponseEntity.ok(ticketService.triageTicket(id, request == null ? new TriageTicketRequest(null, null, null) : request));
    }

    @PatchMapping("/{id}/assign")
    public ResponseEntity<?> assignTicket(@PathVariable Long id, @Valid @RequestBody AssignTicketRequest request) {
        try {
            return ResponseEntity.ok(ticketService.assignTicket(id, request));
        } catch (DomainException exception) {
            if ("INVALID_ASSIGNEE_ROLE".equals(exception.getCode())) {
                return ResponseEntity.badRequest().body("El usuario seleccionado no puede recibir asignaciones.");
            }
            throw exception;
        }
    }

    @PatchMapping("/{id}/start")
    public ResponseEntity<TicketResponse> startTicket(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.startTicket(id));
    }

    @PatchMapping("/{id}/waiting-customer")
    public ResponseEntity<TicketResponse> waitingCustomer(@PathVariable Long id, @Valid @RequestBody WaitingCustomerRequest request) {
        return ResponseEntity.ok(ticketService.moveToWaitingCustomer(id, request));
    }

    @PatchMapping("/{id}/resolve")
    public ResponseEntity<TicketResponse> resolveTicket(@PathVariable Long id, @Valid @RequestBody ResolveTicketRequest request) {
        return ResponseEntity.ok(ticketService.resolveTicket(id, request));
    }

    @PatchMapping("/{id}/close")
    public ResponseEntity<TicketResponse> closeTicket(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.closeTicket(id));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<TicketResponse> cancelTicket(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.cancelTicket(id));
    }
}
