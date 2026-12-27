package org.example.commonwealth.entity.enums.notification;

import lombok.Getter;

@Getter
public enum NotificationStatus {
    SENT("Wysłane"),
    SEEN("Odczytane");
    private final String label;

    NotificationStatus(String label) {
        this.label = label;
    }

}