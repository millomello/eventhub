package com.academy.eventhub.service;

import com.academy.eventhub.dto.TicketBookRequest;
import com.academy.eventhub.dto.TicketResponse;
import com.academy.eventhub.exception.ValidationException;
import com.academy.eventhub.mapper.TicketMapper;
import com.academy.eventhub.model.Event;
import com.academy.eventhub.model.Role;
import com.academy.eventhub.model.RoleName;
import com.academy.eventhub.model.Ticket;
import com.academy.eventhub.model.TicketStatus;
import com.academy.eventhub.model.TicketType;
import com.academy.eventhub.model.User;
import com.academy.eventhub.model.Venue;
import com.academy.eventhub.repository.EventRepository;
import com.academy.eventhub.repository.TicketRepository;
import com.academy.eventhub.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketServiceTest {

    @Test
    void bookTicketCreatesActiveTicketWhenSeatsAreAvailable() {
        User user = user(1L, "user@eventhub.local", RoleName.USER);
        Event event = event(10L, "Test Event", LocalDateTime.now().plusDays(1), 50);
        TicketBookRequest request = new TicketBookRequest();
        request.setType(TicketType.VIP);
        Ticket[] savedTicket = new Ticket[1];

        TicketService ticketService = ticketService(
                fakeTicketRepository(savedTicket, 2L, false, null),
                fakeEventRepository(event),
                fakeUserRepository(user),
                new SimpleTicketMapper()
        );

        TicketResponse result = ticketService.bookTicket(event.getId(), request, user.getEmail());

        assertNotNull(savedTicket[0]);
        assertEquals(TicketStatus.ACTIVE, savedTicket[0].getStatus());
        assertEquals(TicketType.VIP, savedTicket[0].getType());
        assertEquals(TicketType.VIP.getPrice(), savedTicket[0].getPrice());
        assertEquals(TicketType.VIP, result.getType());
    }

    @Test
    void bookTicketThrowsWhenEventIsPast() {
        User user = user(1L, "user@eventhub.local", RoleName.USER);
        Event event = event(10L, "Past Event", LocalDateTime.now().minusDays(1), 50);
        TicketBookRequest request = new TicketBookRequest();
        request.setType(TicketType.STANDARD);

        TicketService ticketService = ticketService(
                fakeTicketRepository(new Ticket[1], 0L, false, null),
                fakeEventRepository(event),
                fakeUserRepository(user),
                new SimpleTicketMapper()
        );

        assertThrows(
                ValidationException.class,
                () -> ticketService.bookTicket(event.getId(), request, user.getEmail())
        );
    }

    @Test
    void bookTicketThrowsWhenUserAlreadyHasActiveTicket() {
        User user = user(1L, "user@eventhub.local", RoleName.USER);
        Event event = event(10L, "Test Event", LocalDateTime.now().plusDays(1), 50);
        TicketBookRequest request = new TicketBookRequest();
        request.setType(TicketType.STANDARD);

        TicketService ticketService = ticketService(
                fakeTicketRepository(new Ticket[1], 2L, true, null),
                fakeEventRepository(event),
                fakeUserRepository(user),
                new SimpleTicketMapper()
        );

        assertThrows(
                ValidationException.class,
                () -> ticketService.bookTicket(event.getId(), request, user.getEmail())
        );
    }

    @Test
    void cancelTicketThrowsWhenUserIsNotOwner() {
        User owner = user(1L, "owner@eventhub.local", RoleName.USER);
        User otherUser = user(2L, "other@eventhub.local", RoleName.USER);

        Ticket ticket = new Ticket();
        ticket.setId(30L);
        ticket.setUser(owner);
        ticket.setEvent(event(10L, "Test Event", LocalDateTime.now().plusDays(1), 50));
        ticket.setStatus(TicketStatus.ACTIVE);

        TicketService ticketService = ticketService(
                fakeTicketRepository(new Ticket[1], 0L, false, ticket),
                fakeEventRepository(event(10L, "Test Event", LocalDateTime.now().plusDays(1), 50)),
                fakeUserRepository(otherUser),
                new SimpleTicketMapper()
        );

        assertThrows(
                ResponseStatusException.class,
                () -> ticketService.cancelTicket(ticket.getId(), otherUser.getEmail())
        );
    }

    @Test
    void cancelTicketThrowsWhenEventIsConcluded() {
        User user = user(1L, "user@eventhub.local", RoleName.USER);

        Ticket ticket = new Ticket();
        ticket.setId(30L);
        ticket.setUser(user);
        ticket.setEvent(event(10L, "Past Event", LocalDateTime.now().minusDays(2), 50));
        ticket.getEvent().setEndsAt(LocalDateTime.now().minusDays(1));
        ticket.setStatus(TicketStatus.ACTIVE);

        TicketService ticketService = ticketService(
                fakeTicketRepository(new Ticket[1], 0L, false, ticket),
                fakeEventRepository(ticket.getEvent()),
                fakeUserRepository(user),
                new SimpleTicketMapper()
        );

        assertThrows(
                ValidationException.class,
                () -> ticketService.cancelTicket(ticket.getId(), user.getEmail())
        );
        assertEquals(TicketStatus.ACTIVE, ticket.getStatus());
    }

    @Test
    void getMyBookingsReturnsFutureEventsBeforeConcludedEvents() {
        User user = user(1L, "user@eventhub.local", RoleName.USER);
        Ticket pastTicket = ticket(30L, user, event(30L, "Past Event", LocalDateTime.now().minusDays(3), 50));
        pastTicket.getEvent().setEndsAt(LocalDateTime.now().minusDays(2));
        Ticket futureTicket = ticket(40L, user, event(40L, "Future Event", LocalDateTime.now().plusDays(1), 50));

        TicketService ticketService = ticketService(
                fakeTicketRepository(new Ticket[1], 0L, false, null, List.of(pastTicket, futureTicket)),
                fakeEventRepository(futureTicket.getEvent()),
                fakeUserRepository(user),
                new SimpleTicketMapper()
        );

        List<TicketResponse> result = ticketService.getMyBookings(user.getEmail());

        assertEquals(40L, result.get(0).getId());
        assertEquals(30L, result.get(1).getId());
    }

    private TicketService ticketService(
            TicketRepository ticketRepository,
            EventRepository eventRepository,
            UserRepository userRepository,
            TicketMapper ticketMapper
    ) {
        return new TicketService(ticketRepository, eventRepository, userRepository, ticketMapper);
    }

    private TicketRepository fakeTicketRepository(
            Ticket[] savedTicket,
            long activeTickets,
            boolean alreadyBooked,
            Ticket existingTicket
    ) {
        return fakeTicketRepository(savedTicket, activeTickets, alreadyBooked, existingTicket, List.of());
    }

    private TicketRepository fakeTicketRepository(
            Ticket[] savedTicket,
            long activeTickets,
            boolean alreadyBooked,
            Ticket existingTicket,
            List<Ticket> bookings
    ) {
        Map<String, Function<Object[], Object>> methods = new HashMap<>();
        methods.put("countByEventIdAndStatus", args -> activeTickets);
        methods.put("existsByUserIdAndEventIdAndStatus", args -> alreadyBooked);
        methods.put("findById", args -> Optional.ofNullable(existingTicket));
        methods.put("findByUserEmailOrderByEventStartsAtAsc", args -> bookings);
        methods.put("save", args -> {
            Ticket ticket = (Ticket) args[0];
            ticket.setId(100L);
            savedTicket[0] = ticket;
            return ticket;
        });
        return fakeRepository(TicketRepository.class, methods);
    }

    private EventRepository fakeEventRepository(Event event) {
        Map<String, Function<Object[], Object>> methods = new HashMap<>();
        methods.put("findById", args -> Optional.of(event));
        return fakeRepository(EventRepository.class, methods);
    }

    private UserRepository fakeUserRepository(User user) {
        Map<String, Function<Object[], Object>> methods = new HashMap<>();
        methods.put("findByEmail", args -> Optional.of(user));
        return fakeRepository(UserRepository.class, methods);
    }

    @SuppressWarnings("unchecked")
    private <T> T fakeRepository(Class<T> repositoryClass, Map<String, Function<Object[], Object>> methods) {
        return (T) Proxy.newProxyInstance(
                repositoryClass.getClassLoader(),
                new Class<?>[]{repositoryClass},
                (proxy, method, args) -> {
                    if (method.getName().equals("toString")) {
                        return repositoryClass.getSimpleName() + " fake";
                    }

                    Function<Object[], Object> implementation = methods.get(method.getName());
                    if (implementation == null) {
                        throw new UnsupportedOperationException("Method not implemented in fake: " + method.getName());
                    }

                    return implementation.apply(args == null ? new Object[0] : args);
                }
        );
    }

    private Event event(Long id, String title, LocalDateTime startsAt, int capacity) {
        Venue venue = new Venue();
        venue.setCapacity(capacity);

        Event event = new Event();
        event.setId(id);
        event.setTitle(title);
        event.setStartsAt(startsAt);
        event.setVenue(venue);
        return event;
    }

    private Ticket ticket(Long id, User user, Event event) {
        Ticket ticket = new Ticket();
        ticket.setId(id);
        ticket.setUser(user);
        ticket.setEvent(event);
        ticket.setType(TicketType.STANDARD);
        ticket.setPrice(TicketType.STANDARD.getPrice());
        ticket.setStatus(TicketStatus.ACTIVE);
        return ticket;
    }

    private User user(Long id, String email, RoleName roleName) {
        Role role = new Role();
        role.setName(roleName);

        User user = new User();
        user.setId(id);
        user.setEmail(email);
        user.setRole(role);
        return user;
    }

    private static class SimpleTicketMapper implements TicketMapper {

        @Override
        public TicketResponse toResponse(Ticket ticket) {
            TicketResponse response = new TicketResponse();
            response.setId(ticket.getId());
            response.setUserId(ticket.getUser().getId());
            response.setUserEmail(ticket.getUser().getEmail());
            response.setEventId(ticket.getEvent().getId());
            response.setEventTitle(ticket.getEvent().getTitle());
            response.setEventStartsAt(ticket.getEvent().getStartsAt());
            response.setEventEndsAt(ticket.getEvent().getEndsAt());
            response.setType(ticket.getType());
            response.setPrice(ticket.getPrice());
            response.setStatus(ticket.getStatus());
            return response;
        }
    }
}
