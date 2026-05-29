package com.academy.eventhub.mapper;

import com.academy.eventhub.dto.EventRequest;
import com.academy.eventhub.dto.EventResponse;
import com.academy.eventhub.dto.SpeakerResponse;
import com.academy.eventhub.dto.TagResponse;
import com.academy.eventhub.model.Event;
import com.academy.eventhub.model.Speaker;
import com.academy.eventhub.model.Tag;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface EventMapper {

    @Mapping(source = "organizer.id", target = "organizerId")
    @Mapping(source = "organizer.email", target = "organizerEmail")
    @Mapping(source = "venue.id", target = "venueId")
    @Mapping(source = "venue.name", target = "venueName")
    @Mapping(target = "availableSeats", ignore = true)
    EventResponse toResponse(Event event);

    List<EventResponse> toResponseList(List<Event> events);

    TagResponse toTagResponse(Tag tag);

    Set<TagResponse> toTagResponseSet(Set<Tag> tags);

    SpeakerResponse toSpeakerResponse(Speaker speaker);

    Set<SpeakerResponse> toSpeakerResponseSet(Set<Speaker> speakers);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "organizer", ignore = true)
    @Mapping(target = "venue", ignore = true)
    @Mapping(target = "tags", ignore = true)
    @Mapping(target = "speakers", ignore = true)
    @Mapping(target = "tickets", ignore = true)
    @Mapping(target = "feedbacks", ignore = true)
    Event fromRequest(EventRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "organizer", ignore = true)
    @Mapping(target = "venue", ignore = true)
    @Mapping(target = "tags", ignore = true)
    @Mapping(target = "speakers", ignore = true)
    @Mapping(target = "tickets", ignore = true)
    @Mapping(target = "feedbacks", ignore = true)
    void updateEventFromRequest(EventRequest request, @MappingTarget Event event);
}
