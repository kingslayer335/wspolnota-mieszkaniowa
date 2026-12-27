package org.example.commonwealth.dto.response.error;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponse(
        String message,
        LocalDateTime date,
        int status,
        Map<String, String> errors // pole -> komunikat, tylko przy błędach walidacji
) {
    public ErrorResponse(String message, int status) {
        this(message, LocalDateTime.now(), status, null);
    }

    public ErrorResponse(String message, int status, Map<String, String> errors) {
        this(message, LocalDateTime.now(), status, errors);
    }
}