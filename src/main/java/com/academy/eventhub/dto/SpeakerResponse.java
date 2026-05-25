package com.academy.eventhub.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SpeakerResponse {

    private Long id;

    private String name;

    private String bio;

    private String photoUrl;
}
