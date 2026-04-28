package com.supportflow.tickets.repository;

import com.supportflow.tickets.entity.Ticket;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TicketRepository extends JpaRepository<Ticket, Long>, JpaSpecificationExecutor<Ticket> {

    @EntityGraph(attributePaths = {"customer", "product", "environment", "createdBy", "assignedTo"})
    Optional<Ticket> findDetailedById(Long id);
}
