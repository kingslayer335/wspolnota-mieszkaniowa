package org.example.commonwealth.mapper;

import org.example.commonwealth.dto.response.NotificationResponse;
import org.example.commonwealth.entity.Notification;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = CommonMapper.class)
public interface NotificationMapper {

    @Mapping(target = "type", source = "notificationType")
    @Mapping(target = "message", source = "notificationType.label")
    NotificationResponse toResponse(Notification notification);
}



