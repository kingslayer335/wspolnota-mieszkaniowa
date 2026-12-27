package org.example.commonwealth.mapper;

import org.example.commonwealth.dto.request.user.UserRequest;
import org.example.commonwealth.dto.response.user.UserResponse;
import org.example.commonwealth.dto.response.user.UserSummaryResponse;
import org.example.commonwealth.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponse toResponse(User user);
    UserSummaryResponse toSummaryResponse(User user);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    User toEntity(UserRequest request);
}