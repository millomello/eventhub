package com.academy.eventhub.dto;

import com.academy.eventhub.model.TicketStatus;
import com.academy.eventhub.model.TicketType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TicketResponse {

    private Long id;

    private Long userId;

    private String userEmail;

    private Long eventId;

    private String eventTitle;

    private LocalDateTime eventStartsAt;

    private LocalDateTime eventEndsAt;

    private TicketType type;

    private BigDecimal price;

    private TicketStatus status;
}
