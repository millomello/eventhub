package com.academy.eventhub.service;

import com.academy.eventhub.dto.EventRatingResponse;
import com.academy.eventhub.dto.FeedbackMeRequest;
import com.academy.eventhub.dto.FeedbackRequest;
import com.academy.eventhub.dto.FeedbackResponse;
import com.academy.eventhub.exception.ResourceNotFoundException;
import com.academy.eventhub.exception.ValidationException;
import com.academy.eventhub.mapper.FeedbackMapper;
import com.academy.eventhub.model.Event;
import com.academy.eventhub.model.Feedback;
import com.academy.eventhub.model.TicketStatus;
import com.academy.eventhub.model.User;
import com.academy.eventhub.repository.EventRepository;
import com.academy.eventhub.repository.FeedbackRepository;
import com.academy.eventhub.repository.TicketRepository;
import com.academy.eventhub.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final TicketRepository ticketRepository;
    private final FeedbackMapper feedbackMapper;

    @Transactional(readOnly = true)
    public List<FeedbackResponse> getAllFeedbacks() {
        return feedbackMapper.toResponseList(feedbackRepository.findAll());
    }

    @Transactional(readOnly = true)
    public FeedbackResponse getFeedbackById(Long id) {
        return feedbackMapper.toResponse(findFeedbackById(id));
    }

    @Transactional(readOnly = true)
    public List<FeedbackResponse> getFeedbacksByEventId(Long eventId) {
        findEventById(eventId);
        return feedbackMapper.toResponseList(feedbackRepository.findByEventIdOrderByIdDesc(eventId));
    }

    @Transactional(readOnly = true)
    public EventRatingResponse getEventRating(Long eventId) {
        findEventById(eventId);

        Double averageRating = feedbackRepository.findAverageRatingByEventId(eventId);
        if (averageRating == null) {
            averageRating = 0.0;
        }

        return new EventRatingResponse(eventId, averageRating);
    }

    @Transactional
    public FeedbackResponse createFeedback(FeedbackRequest request) {
        validateFeedbackCreation(request);

        Feedback feedback = feedbackMapper.fromRequest(request);
        setFeedbackRelations(feedback, request);
        return feedbackMapper.toResponse(feedbackRepository.save(feedback));
    }

    @Transactional
    public FeedbackResponse createFeedbackForAuthenticatedUser(
            Long eventId,
            FeedbackMeRequest request,
            String authenticatedEmail
    ) {
        User user = findUserByEmail(authenticatedEmail);
        Event event = findEventById(eventId);

        validateEventIsConcluded(event);
        validateUserHasActiveTicket(user.getId(), event.getId());

        if (feedbackRepository.existsByUserIdAndEventId(user.getId(), event.getId())) {
            throw new ValidationException("User already reviewed this event");
        }

        Feedback feedback = new Feedback();
        feedback.setUser(user);
        feedback.setEvent(event);
        feedback.setRating(request.getRating());
        feedback.setComment(request.getComment());

        return feedbackMapper.toResponse(feedbackRepository.save(feedback));
    }

    @Transactional
    public FeedbackResponse updateFeedback(Long id, FeedbackRequest request) {
        Feedback feedback = findFeedbackById(id);
        validateFeedbackUpdate(id, request);

        feedbackMapper.updateFeedbackFromRequest(request, feedback);
        setFeedbackRelations(feedback, request);
        return feedbackMapper.toResponse(feedback);
    }

    @Transactional
    public void deleteFeedback(Long id) {
        Feedback feedback = findFeedbackById(id);
        feedbackRepository.delete(feedback);
    }

    private void setFeedbackRelations(Feedback feedback, FeedbackRequest request) {
        feedback.setUser(findUserById(request.getUserId()));
        feedback.setEvent(findEventById(request.getEventId()));
    }

    private void validateFeedbackCreation(FeedbackRequest request) {
        Event event = findEventById(request.getEventId());

        validateEventIsConcluded(event);
        validateUserHasActiveTicket(request.getUserId(), event.getId());

        if (feedbackRepository.existsByUserIdAndEventId(request.getUserId(), event.getId())) {
            throw new ValidationException("User already reviewed this event");
        }
    }

    private void validateFeedbackUpdate(Long feedbackId, FeedbackRequest request) {
        Event event = findEventById(request.getEventId());

        validateEventIsConcluded(event);
        validateUserHasActiveTicket(request.getUserId(), event.getId());

        if (feedbackRepository.existsByUserIdAndEventIdAndIdNot(request.getUserId(), event.getId(), feedbackId)) {
            throw new ValidationException("User already reviewed this event");
        }
    }

    private void validateEventIsConcluded(Event event) {
        if (!event.getEndsAt().isBefore(LocalDateTime.now())) {
            throw new ValidationException("Feedback is allowed only after the event has ended");
        }
    }

    private void validateUserHasActiveTicket(Long userId, Long eventId) {
        boolean hasActiveTicket = ticketRepository.existsByUserIdAndEventIdAndStatus(
                userId,
                eventId,
                TicketStatus.ACTIVE
        );

        if (!hasActiveTicket) {
            throw new ValidationException("User must have an active ticket for this event");
        }
    }

    private Feedback findFeedbackById(Long id) {
        return feedbackRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found"));
    }

    private User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Event findEventById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
    }
}
