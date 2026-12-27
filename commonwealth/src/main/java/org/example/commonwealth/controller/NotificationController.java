package org.example.commonwealth.controller;

import lombok.RequiredArgsConstructor;
import org.example.commonwealth.dto.response.NotificationResponse;
import org.example.commonwealth.entity.User;
import org.example.commonwealth.service.NotificationService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping(value = "/subscribe/{userId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribe(@PathVariable Long userId,
                                @AuthenticationPrincipal User currentUser) {
        return notificationService.subscribe(userId, currentUser);
    }

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getNotifications(Principal principal) {
        return ResponseEntity.ok(notificationService.getNotifications(principal.getName()));
    }

    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<Void> markAsRead(
            @PathVariable Long notificationId,
            Principal principal) {
        notificationService.markNotificationAsRead(notificationId, principal.getName());
        return ResponseEntity.noContent().build();
    }
}