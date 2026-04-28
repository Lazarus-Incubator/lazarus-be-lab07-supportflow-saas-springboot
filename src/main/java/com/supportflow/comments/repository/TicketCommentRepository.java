package com.supportflow.comments.repository;

import com.supportflow.comments.entity.TicketComment;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketCommentRepository extends JpaRepository<TicketComment, Long> {

    @EntityGraph(attributePaths = {"author", "ticket"})
    List<TicketComment> findByTicketIdOrderByCreatedAtAsc(Long ticketId);
}
