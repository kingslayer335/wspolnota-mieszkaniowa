package org.example.commonwealth.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.commonwealth.entity.enums.notification.NotificationStatus;
import org.example.commonwealth.entity.enums.notification.NotificationType;
import org.example.commonwealth.entity.interfaces.Ownable;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Notification implements Ownable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User recipient;

    private String message;

    @Column(nullable = false)
    private NotificationStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private Long targetId;

    private NotificationType notificationType;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @Override
    public User getOwner() {
        return this.recipient;
    }

}