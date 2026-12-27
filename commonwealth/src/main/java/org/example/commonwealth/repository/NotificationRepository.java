package org.example.commonwealth.repository;

import org.example.commonwealth.entity.Notification;
import org.example.commonwealth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByRecipientOrderByCreatedAtDesc(User recipient);
    void deleteByRecipient(User recipient);
}