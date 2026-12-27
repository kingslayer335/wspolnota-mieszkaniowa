package org.example.commonwealth.dto.response.user;

import org.example.commonwealth.entity.enums.UserRole;

import java.util.Set;

public record UserSummaryResponse(
        Long id,
        String name,
        String surname,
        String email,
        Set<UserRole> roles
) {}
