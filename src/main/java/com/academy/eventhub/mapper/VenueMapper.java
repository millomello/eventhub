package com.academy.eventhub.mapper;

import com.academy.eventhub.dto.VenueRequest;
import com.academy.eventhub.dto.VenueResponse;
import com.academy.eventhub.model.Venue;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface VenueMapper {

    VenueResponse toResponse(Venue venue);

    List<VenueResponse> toResponseList(List<Venue> venues);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "events", ignore = true)
    Venue fromRequest(VenueRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "events", ignore = true)
    void updateVenueFromRequest(VenueRequest request, @MappingTarget Venue venue);
}
