package com.academy.eventhub.dto;

import com.academy.eventhub.model.TicketType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TicketBookRequest {

    @NotNull
    private TicketType type;
}
