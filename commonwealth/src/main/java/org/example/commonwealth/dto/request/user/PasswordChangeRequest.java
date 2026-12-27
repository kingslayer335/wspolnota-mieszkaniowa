package org.example.commonwealth.dto.request.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PasswordChangeRequest(
        @NotBlank(message = "{password.old_required}")
        String oldPassword,
        @NotNull(message = "{user.invalid_password_length}")
        @Size(min=8, max = 20, message = "{user.invalid_password_length}")
        @Pattern(regexp = "\\S*", message = "{password.cannot_contain_spaces}")
        String newPassword
) {}