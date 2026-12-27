package org.example.commonwealth.dto.response.Issue;

import org.example.commonwealth.dto.response.user.UserSummaryResponse;
import org.example.commonwealth.entity.enums.issue.IssueCategory;
import org.example.commonwealth.entity.enums.issue.IssueStatus;

import java.time.LocalDateTime;

public record IssueSummaryResponse(
        Long id,
        String title,
        LocalDateTime issueDate,
        IssueCategory category,
        IssueStatus status,
        UserSummaryResponse sender,
        UserSummaryResponse recipient
) {
}
