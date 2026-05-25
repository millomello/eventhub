package com.academy.eventhub.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VenueResponse {

    private Long id;

    private String name;

    private String address;

    private String city;

    private Integer capacity;
}
