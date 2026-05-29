package com.academy.eventhub.mapper;

import com.academy.eventhub.dto.UserResponse;
import com.academy.eventhub.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(source = "role.name", target = "role")
    @Mapping(source = "profile.firstName", target = "firstName")
    @Mapping(source = "profile.lastName", target = "lastName")
    UserResponse toResponse(User user);

    List<UserResponse> toResponseList(List<User> users);

    @Mapping(target = "password", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "profile", ignore = true)
    @Mapping(target = "organizedEvents", ignore = true)
    @Mapping(target = "tickets", ignore = true)
    @Mapping(target = "feedbacks", ignore = true)
    User fromResponse(UserResponse userResponse);

    List<User> fromResponseList(List<UserResponse> userResponses);
}
