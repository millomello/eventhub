package com.academy.eventhub.mapper;

import com.academy.eventhub.dto.SpeakerRequest;
import com.academy.eventhub.dto.SpeakerResponse;
import com.academy.eventhub.model.Speaker;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SpeakerMapper {

    SpeakerResponse toResponse(Speaker speaker);

    List<SpeakerResponse> toResponseList(List<Speaker> speakers);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "events", ignore = true)
    Speaker fromRequest(SpeakerRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "events", ignore = true)
    void updateSpeakerFromRequest(SpeakerRequest request, @MappingTarget Speaker speaker);
}
