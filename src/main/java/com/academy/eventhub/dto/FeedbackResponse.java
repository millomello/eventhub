package com.academy.eventhub.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackResponse {

    private Long id;

    private Long userId;

    private String userEmail;

    private Long eventId;

    private String eventTitle;

    private Integer rating;

    private String comment;
}
