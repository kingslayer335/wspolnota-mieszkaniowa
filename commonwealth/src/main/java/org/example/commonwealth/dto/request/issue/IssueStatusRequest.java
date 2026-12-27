package org.example.commonwealth.dto.request.issue;

import jakarta.validation.constraints.NotNull;
import org.example.commonwealth.entity.enums.issue.IssueStatus;

public record IssueStatusRequest(

        @NotNull
        IssueStatus status
) {

}
