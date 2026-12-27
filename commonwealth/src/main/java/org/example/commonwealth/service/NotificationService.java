package org.example.commonwealth.service;

import lombok.RequiredArgsConstructor;
import org.example.commonwealth.dto.response.NotificationResponse;
import org.example.commonwealth.entity.Notification;
import org.example.commonwealth.entity.User;
import org.example.commonwealth.entity.enums.notification.NotificationStatus;
import org.example.commonwealth.entity.enums.notification.NotificationType;
import org.example.commonwealth.entity.enums.UserRole;
import org.example.commonwealth.exception.ResourceNotFoundException;
import org.example.commonwealth.mapper.NotificationMapper;
import org.example.commonwealth.repository.NotificationRepository;
import org.example.commonwealth.repository.UserRepository;
import org.example.commonwealth.service.auth.SecurityService;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final SecurityService securityService;
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final NotificationMapper mapper;
    private final Map<Long, SseEmitter> emitters = new ConcurrentHashMap<>();

    public SseEmitter subscribe(Long userId, User currentUser) {
        securityService.validateOwnership(currentUser, userId);
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE); //
        emitters.put(userId, emitter);
        emitter.onCompletion(() -> emitters.remove(userId, emitter));
        emitter.onTimeout(() -> emitters.remove(userId, emitter));
        emitter.onError((e) -> emitters.remove(userId, emitter));
        return emitter;
    }

    private void sendViaSse(Long userId, NotificationResponse response) {
        SseEmitter emitter = emitters.get(userId);
        if (emitter != null) {
            try {
                emitter.send(SseEmitter.event()
                        .name("new-notification")
                        .data(response));
            } catch (IOException | IllegalStateException e) {
                emitters.remove(userId, emitter);
            }
        }
    }

    public void sendNotification(Long userId, NotificationType type, Long targetId) {
        User recipient = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("user.not_found"));
        mapToResponse(recipient, type, targetId);
    }

    public void sendNotification(NotificationType type, Long targetId) {
        User admin = userRepository.findFirstByRolesContainingOrderByCreatedAtAsc(UserRole.ROLE_ADMIN);
        mapToResponse(admin, type, targetId);
    }

    public void sendNotificationToAllUsers(Long targetId, NotificationType type) {
        for (User user : userRepository.findAllExclusivelyByRole(UserRole.ROLE_USER)) {
            mapToResponse(user, type, targetId);
        }
    }

    public void markNotificationAsRead(Long notificationId, String email) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("notification.not_exists_by_id"));
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("user.not_found"));
        securityService.validateOwnershipByResource(user, notification);
        notification.setStatus(NotificationStatus.SEEN);
        notificationRepository.save(notification);
    }

    public List<NotificationResponse> getNotifications(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("user.not_found"));
        return notificationRepository.findByRecipientOrderByCreatedAtDesc(user).stream()
                .map(mapper::toResponse)
                .toList();
    }

    // helpery

    public void mapToResponse(User user, NotificationType type, Long targetId) {
        Notification notification = Notification.builder()
                .recipient(user)
                .status(NotificationStatus.SENT)
                .targetId(targetId)
                .notificationType(type)
                .build();
        notificationRepository.save(notification);
        sendViaSse(user.getId(), mapper.toResponse(notification));
    }
}
