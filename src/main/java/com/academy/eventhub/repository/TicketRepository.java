package com.academy.eventhub.repository;

import com.academy.eventhub.model.Ticket;
import com.academy.eventhub.model.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    long countByEventIdAndStatus(Long eventId, TicketStatus status);

    boolean existsByUserIdAndEventIdAndStatus(Long userId, Long eventId, TicketStatus status);

    List<Ticket> findByUserEmailOrderByEventStartsAtAsc(String email);
}
