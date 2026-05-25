package com.academy.eventhub.mapper;

import com.academy.eventhub.dto.ProfileRequest;
import com.academy.eventhub.dto.ProfileMeRequest;
import com.academy.eventhub.dto.ProfileResponse;
import com.academy.eventhub.model.Profile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProfileMapper {

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.email", target = "userEmail")
    ProfileResponse toResponse(Profile profile);

    List<ProfileResponse> toResponseList(List<Profile> profiles);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    Profile fromRequest(ProfileRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    void updateProfileFromRequest(ProfileRequest request, @MappingTarget Profile profile);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    void updateProfileFromMeRequest(ProfileMeRequest request, @MappingTarget Profile profile);
}
