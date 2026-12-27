package org.example.commonwealth.dto.request.issue;

import jakarta.validation.constraints.NotBlank;

public record IssueReplyRequest(
        @NotBlank(message = "Wiadomość nie może być pusta")
        String message
) {

}
