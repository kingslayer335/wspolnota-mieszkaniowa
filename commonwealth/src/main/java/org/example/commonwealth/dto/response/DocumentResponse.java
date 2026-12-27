package org.example.commonwealth.dto.response;

import org.example.commonwealth.dto.response.user.UserSummaryResponse;

import java.time.LocalDateTime;
import java.util.List;

public record DocumentResponse(
        Long id,
        String name,
        String documentType,
        LocalDateTime documentDate,
        UserSummaryResponse owner,
        List<AttachmentResponse> attachments
) {
}
