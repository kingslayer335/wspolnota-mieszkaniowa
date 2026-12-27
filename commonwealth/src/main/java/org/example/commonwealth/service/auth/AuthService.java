package org.example.commonwealth.service.auth;

import lombok.RequiredArgsConstructor;
import org.example.commonwealth.dto.response.auth.AuthResponse;
import org.example.commonwealth.entity.enums.UserRole;
import org.example.commonwealth.service.UserService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import java.util.HashSet;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final JwtService jwtService;

    public AuthResponse login(String email, String password) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );
        var user = userService.findUserByEmail(email);
        String jwtToken = jwtService.generateJwtToken(user.getEmail());
        return new AuthResponse(jwtToken, email, new HashSet<>(user.getRoles()));
    }

}
