package com.academy.eventhub.service;

import com.academy.eventhub.dto.EventRequest;
import com.academy.eventhub.dto.EventResponse;
import com.academy.eventhub.exception.ResourceNotFoundException;
import com.academy.eventhub.exception.ValidationException;
import com.academy.eventhub.mapper.EventMapper;
import com.academy.eventhub.model.Event;
import com.academy.eventhub.model.RoleName;
import com.academy.eventhub.model.Speaker;
import com.academy.eventhub.model.Tag;
import com.academy.eventhub.model.TicketStatus;
import com.academy.eventhub.model.User;
import com.academy.eventhub.model.Venue;
import com.academy.eventhub.repository.EventRepository;
import com.academy.eventhub.repository.SpeakerRepository;
import com.academy.eventhub.repository.TagRepository;
import com.academy.eventhub.repository.TicketRepository;
import com.academy.eventhub.repository.UserRepository;
import com.academy.eventhub.repository.VenueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final VenueRepository venueRepository;
    private final TagRepository tagRepository;
    private final SpeakerRepository speakerRepository;
    private final TicketRepository ticketRepository;
    private final EventMapper eventMapper;

    @Transactional(readOnly = true)
    public Page<EventResponse> getAllEvents(
            LocalDate date,
            Set<Long> tagIds,
            Long venueId,
            Long organizerId,
            Pageable pageable
    ) {
        LocalDateTime startOfDay = date != null ? date.atStartOfDay() : null;
        LocalDateTime startOfNextDay = date != null ? date.plusDays(1).atStartOfDay() : null;

        if (tagIds == null || tagIds.isEmpty()) {
            if (date == null) {
                return eventRepository.findAllWithFiltersWithoutDate(venueId, organizerId, pageable)
                        .map(this::toResponseWithAvailableSeats);
            }

            return eventRepository.findAllWithFilters(startOfDay, startOfNextDay, venueId, organizerId, pageable)
                    .map(this::toResponseWithAvailableSeats);
        }

        if (date == null) {
            return eventRepository.findAllWithFiltersAndAllTagsWithoutDate(
                            tagIds,
                            tagIds.size(),
                            venueId,
                            organizerId,
                            pageable
                    )
                    .map(this::toResponseWithAvailableSeats);
        }

        return eventRepository.findAllWithFiltersAndAllTags(
                        startOfDay,
                        startOfNextDay,
                        tagIds,
                        tagIds.size(),
                        venueId,
                        organizerId,
                        pageable
                )
                .map(this::toResponseWithAvailableSeats);
    }

    @Transactional(readOnly = true)
    public EventResponse getEventById(Long id) {
        return toResponseWithAvailableSeats(findEventById(id));
    }

    @Transactional
    public EventResponse createEvent(EventRequest request, String authenticatedEmail) {
        validateDates(request);

        User authenticatedUser = findUserByEmail(authenticatedEmail);
        validateCanCreateEvent(authenticatedUser, request);

        Event event = eventMapper.fromRequest(request);
        setEventRelations(event, request);

        return toResponseWithAvailableSeats(eventRepository.save(event));
    }

    @Transactional
    public EventResponse updateEvent(Long id, EventRequest request, String authenticatedEmail) {
        validateDates(request);

        User authenticatedUser = findUserByEmail(authenticatedEmail);
        Event event = findEventById(id);
        validateCanUpdateEvent(authenticatedUser, event, request);

        eventMapper.updateEventFromRequest(request, event);
        setEventRelations(event, request);

        return toResponseWithAvailableSeats(event);
    }

    @Transactional
    public void deleteEvent(Long id) {
        Event event = findEventById(id);
        eventRepository.delete(event);
    }

    private void validateDates(EventRequest request) {
        if (!request.getEndsAt().isAfter(request.getStartsAt())) {
            throw new ValidationException("Event end date must be after start date");
        }
    }

    private EventResponse toResponseWithAvailableSeats(Event event) {
        return addAvailableSeats(eventMapper.toResponse(event));
    }

    private EventResponse addAvailableSeats(EventResponse response) {
        long activeTickets = ticketRepository.countByEventIdAndStatus(response.getId(), TicketStatus.ACTIVE);
        int venueCapacity = findVenueById(response.getVenueId()).getCapacity();
        response.setAvailableSeats(venueCapacity - (int) activeTickets);
        return response;
    }

    private void setEventRelations(Event event, EventRequest request) {
        User organizer = findUserById(request.getOrganizerId());
        validateOrganizerRole(organizer);

        Venue venue = findVenueById(request.getVenueId());

        event.setOrganizer(organizer);
        event.setVenue(venue);
        event.setTags(findTagsByIds(request.getTagIds()));
        event.setSpeakers(findSpeakersByIds(request.getSpeakerIds()));
    }

    private void validateCanCreateEvent(User authenticatedUser, EventRequest request) {
        if (isAdmin(authenticatedUser)) {
            return;
        }

        if (!authenticatedUser.getId().equals(request.getOrganizerId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Organizer can create only own events");
        }
    }

    private void validateCanUpdateEvent(User authenticatedUser, Event event, EventRequest request) {
        if (isAdmin(authenticatedUser)) {
            return;
        }

        boolean ownsEvent = event.getOrganizer().getId().equals(authenticatedUser.getId());
        boolean keepsSameOrganizer = request.getOrganizerId().equals(authenticatedUser.getId());

        if (!ownsEvent || !keepsSameOrganizer) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Organizer can update only own events");
        }
    }

    private boolean isAdmin(User user) {
        return user.getRole().getName() == RoleName.ADMIN;
    }

    private void validateOrganizerRole(User organizer) {
        RoleName roleName = organizer.getRole().getName();

        if (roleName != RoleName.ORGANIZER && roleName != RoleName.ADMIN) {
            throw new ValidationException("Event organizer must have ORGANIZER or ADMIN role");
        }
    }

    private Set<Tag> findTagsByIds(Set<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return new HashSet<>();
        }

        List<Tag> tags = tagRepository.findAllById(tagIds);

        if (tags.size() != tagIds.size()) {
            throw new ResourceNotFoundException("One or more tags were not found");
        }

        return new HashSet<>(tags);
    }

    private Set<Speaker> findSpeakersByIds(Set<Long> speakerIds) {
        if (speakerIds == null || speakerIds.isEmpty()) {
            return new HashSet<>();
        }

        List<Speaker> speakers = speakerRepository.findAllById(speakerIds);

        if (speakers.size() != speakerIds.size()) {
            throw new ResourceNotFoundException("One or more speakers were not found");
        }

        return new HashSet<>(speakers);
    }

    private Event findEventById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
    }

    private User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Venue findVenueById(Long id) {
        return venueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venue not found"));
    }
}
