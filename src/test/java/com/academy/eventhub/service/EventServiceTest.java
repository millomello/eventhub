package com.academy.eventhub.service;

import com.academy.eventhub.dto.EventRequest;
import com.academy.eventhub.dto.EventResponse;
import com.academy.eventhub.dto.SpeakerResponse;
import com.academy.eventhub.dto.TagResponse;
import com.academy.eventhub.exception.ValidationException;
import com.academy.eventhub.mapper.EventMapper;
import com.academy.eventhub.model.Event;
import com.academy.eventhub.model.Role;
import com.academy.eventhub.model.RoleName;
import com.academy.eventhub.model.Speaker;
import com.academy.eventhub.model.Tag;
import com.academy.eventhub.model.User;
import com.academy.eventhub.model.Venue;
import com.academy.eventhub.repository.EventRepository;
import com.academy.eventhub.repository.SpeakerRepository;
import com.academy.eventhub.repository.TagRepository;
import com.academy.eventhub.repository.TicketRepository;
import com.academy.eventhub.repository.UserRepository;
import com.academy.eventhub.repository.VenueRepository;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EventServiceTest {

    @Test
    void createEventCreatesEventWhenOrganizerOwnsEvent() {
        User organizer = user(1L, "organizer@eventhub.local", RoleName.ORGANIZER);
        Venue venue = venue(10L, "Teatro Test", 100);
        Tag tag = new Tag();
        tag.setId(20L);

        EventRequest request = eventRequest();
        request.setOrganizerId(organizer.getId());
        request.setVenueId(venue.getId());
        request.setTagIds(Set.of(tag.getId()));

        Event[] savedEvent = new Event[1];

        EventService eventService = eventService(
                fakeEventRepository(savedEvent),
                fakeUserRepository(organizer),
                fakeVenueRepository(venue),
                fakeTagRepository(List.of(tag)),
                fakeSpeakerRepository(List.of()),
                fakeTicketRepository(3L),
                new SimpleEventMapper()
        );

        EventResponse result = eventService.createEvent(request, organizer.getEmail());

        assertEquals(97, result.getAvailableSeats());
        assertNotNull(savedEvent[0]);
        assertEquals(organizer, savedEvent[0].getOrganizer());
        assertEquals(venue, savedEvent[0].getVenue());
        assertEquals(1, savedEvent[0].getTags().size());
    }

    @Test
    void createEventThrowsWhenOrganizerCreatesForAnotherUser() {
        User authenticatedUser = user(1L, "organizer@eventhub.local", RoleName.ORGANIZER);
        EventRequest request = eventRequest();
        request.setOrganizerId(2L);

        EventService eventService = eventService(
                fakeEventRepository(new Event[1]),
                fakeUserRepository(authenticatedUser),
                fakeVenueRepository(venue(10L, "Teatro Test", 100)),
                fakeTagRepository(List.of()),
                fakeSpeakerRepository(List.of()),
                fakeTicketRepository(0L),
                new SimpleEventMapper()
        );

        assertThrows(
                ResponseStatusException.class,
                () -> eventService.createEvent(request, authenticatedUser.getEmail())
        );
    }

    @Test
    void createEventThrowsWhenEndDateIsBeforeStartDate() {
        EventRequest request = eventRequest();
        request.setStartsAt(LocalDateTime.now().plusDays(2));
        request.setEndsAt(LocalDateTime.now().plusDays(1));

        EventService eventService = eventService(
                fakeEventRepository(new Event[1]),
                fakeUserRepository(user(1L, "organizer@eventhub.local", RoleName.ORGANIZER)),
                fakeVenueRepository(venue(10L, "Teatro Test", 100)),
                fakeTagRepository(List.of()),
                fakeSpeakerRepository(List.of()),
                fakeTicketRepository(0L),
                new SimpleEventMapper()
        );

        assertThrows(
                ValidationException.class,
                () -> eventService.createEvent(request, "organizer@eventhub.local")
        );
    }

    private EventService eventService(
            EventRepository eventRepository,
            UserRepository userRepository,
            VenueRepository venueRepository,
            TagRepository tagRepository,
            SpeakerRepository speakerRepository,
            TicketRepository ticketRepository,
            EventMapper eventMapper
    ) {
        return new EventService(
                eventRepository,
                userRepository,
                venueRepository,
                tagRepository,
                speakerRepository,
                ticketRepository,
                eventMapper
        );
    }

    private EventRepository fakeEventRepository(Event[] savedEvent) {
        Map<String, Function<Object[], Object>> methods = new HashMap<>();
        methods.put("save", args -> {
            Event event = (Event) args[0];
            event.setId(30L);
            savedEvent[0] = event;
            return event;
        });
        return fakeRepository(EventRepository.class, methods);
    }

    private UserRepository fakeUserRepository(User user) {
        Map<String, Function<Object[], Object>> methods = new HashMap<>();
        methods.put("findByEmail", args -> Optional.of(user));
        methods.put("findById", args -> Optional.of(user));
        return fakeRepository(UserRepository.class, methods);
    }

    private VenueRepository fakeVenueRepository(Venue venue) {
        Map<String, Function<Object[], Object>> methods = new HashMap<>();
        methods.put("findById", args -> Optional.of(venue));
        return fakeRepository(VenueRepository.class, methods);
    }

    private TagRepository fakeTagRepository(List<Tag> tags) {
        Map<String, Function<Object[], Object>> methods = new HashMap<>();
        methods.put("findAllById", args -> tags);
        return fakeRepository(TagRepository.class, methods);
    }

    private SpeakerRepository fakeSpeakerRepository(List<Speaker> speakers) {
        Map<String, Function<Object[], Object>> methods = new HashMap<>();
        methods.put("findAllById", args -> speakers);
        return fakeRepository(SpeakerRepository.class, methods);
    }

    private TicketRepository fakeTicketRepository(long activeTickets) {
        Map<String, Function<Object[], Object>> methods = new HashMap<>();
        methods.put("countByEventIdAndStatus", args -> activeTickets);
        return fakeRepository(TicketRepository.class, methods);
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

    private EventRequest eventRequest() {
        EventRequest request = new EventRequest();
        request.setTitle("Test Event");
        request.setDescription("Description");
        request.setStartsAt(LocalDateTime.now().plusDays(1));
        request.setEndsAt(LocalDateTime.now().plusDays(1).plusHours(2));
        request.setOrganizerId(1L);
        request.setVenueId(10L);
        request.setTagIds(Set.of());
        request.setSpeakerIds(Set.of());
        return request;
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

    private Venue venue(Long id, String name, int capacity) {
        Venue venue = new Venue();
        venue.setId(id);
        venue.setName(name);
        venue.setCapacity(capacity);
        return venue;
    }

    private static class SimpleEventMapper implements EventMapper {

        @Override
        public EventResponse toResponse(Event event) {
            EventResponse response = new EventResponse();
            response.setId(event.getId());
            response.setTitle(event.getTitle());
            response.setDescription(event.getDescription());
            response.setStartsAt(event.getStartsAt());
            response.setEndsAt(event.getEndsAt());
            response.setOrganizerId(event.getOrganizer().getId());
            response.setOrganizerEmail(event.getOrganizer().getEmail());
            response.setVenueId(event.getVenue().getId());
            response.setVenueName(event.getVenue().getName());
            return response;
        }

        @Override
        public List<EventResponse> toResponseList(List<Event> events) {
            return events.stream().map(this::toResponse).toList();
        }

        @Override
        public TagResponse toTagResponse(Tag tag) {
            return new TagResponse(tag.getId(), tag.getName());
        }

        @Override
        public Set<TagResponse> toTagResponseSet(Set<Tag> tags) {
            return Set.of();
        }

        @Override
        public SpeakerResponse toSpeakerResponse(Speaker speaker) {
            return new SpeakerResponse(speaker.getId(), speaker.getName(), speaker.getBio(), speaker.getPhotoUrl());
        }

        @Override
        public Set<SpeakerResponse> toSpeakerResponseSet(Set<Speaker> speakers) {
            return Set.of();
        }

        @Override
        public Event fromRequest(EventRequest request) {
            Event event = new Event();
            event.setTitle(request.getTitle());
            event.setDescription(request.getDescription());
            event.setStartsAt(request.getStartsAt());
            event.setEndsAt(request.getEndsAt());
            return event;
        }

        @Override
        public void updateEventFromRequest(EventRequest request, Event event) {
            event.setTitle(request.getTitle());
            event.setDescription(request.getDescription());
            event.setStartsAt(request.getStartsAt());
            event.setEndsAt(request.getEndsAt());
        }
    }
}
