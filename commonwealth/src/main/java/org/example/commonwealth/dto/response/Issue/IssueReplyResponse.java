package org.example.commonwealth.dto.response.Issue;

import org.example.commonwealth.dto.response.AttachmentResponse;
import org.example.commonwealth.dto.response.user.UserSummaryResponse;

import java.time.LocalDateTime;
import java.util.List;

public record IssueReplyResponse(
        Long id,
        String message,
        UserSummaryResponse responder,
        LocalDateTime replyDate,
        List<AttachmentResponse> attachments

) {
}
