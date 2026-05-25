package com.academy.eventhub.dto;

import com.academy.eventhub.model.RoleName;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserRoleRequest {

    @NotNull
    private RoleName role;
}
