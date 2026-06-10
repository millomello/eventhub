package com.academy.eventhub.controller;

import com.academy.eventhub.dto.EventRequest;
import com.academy.eventhub.dto.EventRatingResponse;
import com.academy.eventhub.dto.EventResponse;
import com.academy.eventhub.dto.FeedbackMeRequest;
import com.academy.eventhub.dto.FeedbackResponse;
import com.academy.eventhub.service.FeedbackService;
import com.academy.eventhub.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/events")
@RequiredArgsConstructor
@Tag(name = "Events", description = "Event browsing, filtering, booking management and ratings")
public class EventController {

    private final EventService eventService;
    private final FeedbackService feedbackService;

    @GetMapping
    @Operation(summary = "List events with filters, pagination and sorting")
    public Page<EventResponse> getAllEvents(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Set<Long> tagIds,
            @RequestParam(required = false) Long venueId,
            @RequestParam(required = false) Long organizerId,
            Pageable pageable
    ) {
        return eventService.getAllEvents(date, tagIds, venueId, organizerId, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get event by id")
    public EventResponse getEventById(@PathVariable Long id) {
        return eventService.getEventById(id);
    }

    @GetMapping("/{id}/rating")
    @Operation(summary = "Get average rating for an event")
    public EventRatingResponse getEventRating(@PathVariable Long id) {
        return feedbackService.getEventRating(id);
    }

    @GetMapping("/{id}/feedbacks")
    @Operation(summary = "List feedbacks for an event")
    public List<FeedbackResponse> getEventFeedbacks(@PathVariable Long id) {
        return feedbackService.getFeedbacksByEventId(id);
    }

    @PostMapping("/{id}/feedback")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create feedback for an event")
    public FeedbackResponse createFeedbackForEvent(
            @PathVariable Long id,
            Authentication authentication,
            @Valid @RequestBody FeedbackMeRequest request
    ) {
        return feedbackService.createFeedbackForAuthenticatedUser(id, request, authentication.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create an event")
    public EventResponse createEvent(Authentication authentication, @Valid @RequestBody EventRequest request) {
        return eventService.createEvent(request, authentication.getName());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an event")
    public EventResponse updateEvent(
            @PathVariable Long id,
            Authentication authentication,
            @Valid @RequestBody EventRequest request
    ) {
        return eventService.updateEvent(id, request, authentication.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete an event")
    public void deleteEvent(@PathVariable Long id) {
        eventService.deleteEvent(id);
    }
}
