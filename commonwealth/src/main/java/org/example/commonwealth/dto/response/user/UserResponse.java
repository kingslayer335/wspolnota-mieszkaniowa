package org.example.commonwealth.dto.response.user;

import org.example.commonwealth.entity.enums.UserRole;

import java.time.LocalDateTime;
import java.util.Set;

public record UserResponse(
        Long id,
        String name,
        String surname,
        String email,
        String phone,
        LocalDateTime createdAt,
        Set<UserRole> roles
) {
}
