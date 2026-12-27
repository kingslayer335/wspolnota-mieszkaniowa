package org.example.commonwealth.dto.request.user;
import jakarta.validation.constraints.*;

public record UserRequest (
    @NotBlank(message = "{user.name_required}")
    String name,

    @NotBlank(message = "{user.surname_required}")
    String surname,

    @Email(message = "{user.invalid_email}")
    @NotBlank(message = "{user.invalid_email}")
    String email,

    @NotBlank(message = "{user.phone_required}")
    String phone,

    @NotNull(message = "{user.invalid_password_length}")
    @Size(min=8, max = 20, message = "{user.invalid_password_length}")
    @Pattern(regexp = "\\S*", message = "{password.cannot_contain_spaces}")
    String password
) {

}
