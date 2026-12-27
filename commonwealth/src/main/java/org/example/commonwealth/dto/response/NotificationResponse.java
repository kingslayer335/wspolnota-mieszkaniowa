package org.example.commonwealth.dto.response;

import org.example.commonwealth.entity.enums.notification.NotificationStatus;
import org.example.commonwealth.entity.enums.notification.NotificationType;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        String message,
        LocalDateTime createdAt,
        Long targetId,
        NotificationType type,
        NotificationStatus status
) {
}
