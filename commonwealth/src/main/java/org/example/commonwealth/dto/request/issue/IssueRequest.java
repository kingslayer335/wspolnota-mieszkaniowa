package org.example.commonwealth.dto.request.issue;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.example.commonwealth.entity.enums.issue.IssueCategory;

public record IssueRequest(

        @NotBlank
        String title,
        @NotBlank
        String description,
        @NotNull
        IssueCategory category,
        Long relatedEntityId,
        Long recipientId

) {

}
