package com.academy.eventhub.controller;

import com.academy.eventhub.dto.TicketBookRequest;
import com.academy.eventhub.dto.TicketResponse;
import com.academy.eventhub.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Tickets", description = "Ticket booking and cancellation")
public class TicketController {

    private final TicketService ticketService;

    @PostMapping("/events/{id}/book")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Book a ticket for an event")
    public TicketResponse bookTicket(
            @PathVariable Long id,
            Authentication authentication,
            @Valid @RequestBody TicketBookRequest request
    ) {
        return ticketService.bookTicket(id, request, authentication.getName());
    }

    @DeleteMapping("/tickets/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Cancel a ticket booking",
            description = "Marks the ticket as CANCELLED without deleting the database record."
    )
    public void cancelTicket(@PathVariable Long id, Authentication authentication) {
        ticketService.cancelTicket(id, authentication.getName());
    }
}
