package com.academy.eventhub.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ProfileRequest {

    @Size(max = 100)
    private String firstName;

    @Size(max = 100)
    private String lastName;

    @Size(max = 1000)
    private String bio;

    @Size(max = 100)
    private String city;

    @Size(max = 500)
    private String photoUrl;

    @NotNull
    @Positive
    private Long userId;
}
