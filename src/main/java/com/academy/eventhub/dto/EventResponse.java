package com.academy.eventhub.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EventResponse {

    private Long id;

    private String title;

    private String description;

    private LocalDateTime startsAt;

    private LocalDateTime endsAt;

    private Long organizerId;

    private String organizerEmail;

    private Long venueId;

    private String venueName;

    private Integer availableSeats;

    private Set<TagResponse> tags;

    private Set<SpeakerResponse> speakers;
}
