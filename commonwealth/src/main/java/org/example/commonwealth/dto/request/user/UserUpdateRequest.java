package org.example.commonwealth.dto.request.user;

import jakarta.validation.constraints.NotBlank;

public record UserUpdateRequest(

        @NotBlank(message = "{user.name_required}")
        String name,

        @NotBlank(message = "{user.surname_required}")
        String surname,

        @NotBlank(message = "{user.phone_required}")
        String phone

) {
}
