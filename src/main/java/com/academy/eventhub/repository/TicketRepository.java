package com.academy.eventhub.repository;

import com.academy.eventhub.model.Ticket;
import com.academy.eventhub.model.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    long countByEventIdAndStatus(Long eventId, TicketStatus status);

    boolean existsByUserIdAndEventIdAndStatus(Long userId, Long eventId, TicketStatus status);
}
