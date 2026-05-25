package com.academy.eventhub.dto;

import com.academy.eventhub.model.RoleName;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private Long id;
    private String email;
    private RoleName role;
    private boolean banned;
    private String firstName;
    private String lastName;
}
