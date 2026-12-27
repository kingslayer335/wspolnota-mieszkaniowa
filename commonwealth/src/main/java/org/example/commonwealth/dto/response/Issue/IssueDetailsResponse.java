package org.example.commonwealth.dto.response.Issue;

import java.util.List;

public record IssueDetailsResponse(
        IssueResponse issue,
        List<IssueReplyResponse> replies
) {
}
