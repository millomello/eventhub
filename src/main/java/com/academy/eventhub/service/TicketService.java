package com.academy.eventhub.service;

import com.academy.eventhub.dto.TicketBookRequest;
import com.academy.eventhub.dto.TicketResponse;
import com.academy.eventhub.exception.ResourceNotFoundException;
import com.academy.eventhub.exception.ValidationException;
import com.academy.eventhub.mapper.TicketMapper;
import com.academy.eventhub.model.Event;
import com.academy.eventhub.model.RoleName;
import com.academy.eventhub.model.Ticket;
import com.academy.eventhub.model.TicketStatus;
import com.academy.eventhub.model.User;
import com.academy.eventhub.repository.EventRepository;
import com.academy.eventhub.repository.TicketRepository;
import com.academy.eventhub.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final TicketMapper ticketMapper;

    @Transactional
    public TicketResponse bookTicket(Long eventId, TicketBookRequest request, String authenticatedEmail) {
        User user = findUserByEmail(authenticatedEmail);
        Event event = findEventById(eventId);

        validateEventIsNotPast(event);
        validateAvailableSeats(event);
        validateUserHasNoActiveTicket(user, event);

        Ticket ticket = new Ticket();
        ticket.setUser(user);
        ticket.setEvent(event);
        ticket.setType(request.getType());
        ticket.setPrice(request.getType().getPrice());
        ticket.setStatus(TicketStatus.ACTIVE);

        return ticketMapper.toResponse(ticketRepository.save(ticket));
    }

    @Transactional
    public void cancelTicket(Long id, String authenticatedEmail) {
        User user = findUserByEmail(authenticatedEmail);
        Ticket ticket = findTicketById(id);

        if (!ticket.getUser().getId().equals(user.getId()) && !isAdmin(user)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can cancel only your own tickets");
        }

        if (ticket.getStatus() == TicketStatus.CANCELLED) {
            throw new ValidationException("Ticket is already cancelled");
        }

        validateTicketEventIsNotConcluded(ticket);

        ticket.setStatus(TicketStatus.CANCELLED);
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> getMyBookings(String authenticatedEmail) {
        return ticketRepository.findByUserEmailOrderByEventStartsAtAsc(authenticatedEmail)
                .stream()
                .sorted(Comparator
                        .comparing(this::isTicketEventConcluded)
                        .thenComparing(ticket -> ticket.getEvent().getStartsAt()))
                .map(ticketMapper::toResponse)
                .toList();
    }

    private void validateEventIsNotPast(Event event) {
        if (event.getStartsAt().isBefore(LocalDateTime.now())) {
            throw new ValidationException("Cannot book past events");
        }
    }

    private void validateAvailableSeats(Event event) {
        long activeTickets = ticketRepository.countByEventIdAndStatus(event.getId(), TicketStatus.ACTIVE);
        int availableSeats = event.getVenue().getCapacity() - (int) activeTickets;

        if (availableSeats <= 0) {
            throw new ValidationException("No seats available for this event");
        }
    }

    private void validateUserHasNoActiveTicket(User user, Event event) {
        boolean hasActiveTicket = ticketRepository.existsByUserIdAndEventIdAndStatus(
                user.getId(),
                event.getId(),
                TicketStatus.ACTIVE
        );

        if (hasActiveTicket) {
            throw new ValidationException("User already has an active ticket for this event");
        }
    }

    private void validateTicketEventIsNotConcluded(Ticket ticket) {
        if (isTicketEventConcluded(ticket)) {
            throw new ValidationException("Cannot cancel tickets for concluded events");
        }
    }

    private boolean isTicketEventConcluded(Ticket ticket) {
        Event event = ticket.getEvent();
        LocalDateTime eventEnd = event.getEndsAt() != null ? event.getEndsAt() : event.getStartsAt();
        return eventEnd.isBefore(LocalDateTime.now());
    }

    private boolean isAdmin(User user) {
        return user.getRole().getName() == RoleName.ADMIN;
    }

    private Ticket findTicketById(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));
    }

    private Event findEventById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
