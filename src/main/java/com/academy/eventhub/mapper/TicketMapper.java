package com.academy.eventhub.mapper;

import com.academy.eventhub.dto.TicketResponse;
import com.academy.eventhub.model.Ticket;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TicketMapper {

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.email", target = "userEmail")
    @Mapping(source = "event.id", target = "eventId")
    @Mapping(source = "event.title", target = "eventTitle")
    @Mapping(source = "event.startsAt", target = "eventStartsAt")
    @Mapping(source = "event.endsAt", target = "eventEndsAt")
    TicketResponse toResponse(Ticket ticket);
}
