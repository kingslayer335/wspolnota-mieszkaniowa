package org.example.commonwealth.dto.response.auth;


import org.example.commonwealth.entity.enums.UserRole;

import java.util.Set;

public record AuthResponse(
        String token,
        String type,
        String username,
        Set<UserRole> roles
) {
    public AuthResponse(String token, String username, Set<UserRole> roles) {
        this(token, "Bearer", username, roles);
    }

}