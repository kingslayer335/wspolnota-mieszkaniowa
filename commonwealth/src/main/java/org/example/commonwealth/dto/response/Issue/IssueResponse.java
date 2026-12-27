package org.example.commonwealth.dto.response.Issue;

import org.example.commonwealth.dto.response.AttachmentResponse;
import org.example.commonwealth.dto.response.user.UserSummaryResponse;
import org.example.commonwealth.entity.enums.issue.IssueCategory;
import org.example.commonwealth.entity.enums.issue.IssueStatus;

import java.time.LocalDateTime;
import java.util.List;

public record IssueResponse(
        Long id,
        String title,
        String description,
        LocalDateTime issueDate,
        IssueStatus status,
        IssueCategory category,
        List<AttachmentResponse> attachments,
        UserSummaryResponse sender,
        UserSummaryResponse recipient
) {
}
