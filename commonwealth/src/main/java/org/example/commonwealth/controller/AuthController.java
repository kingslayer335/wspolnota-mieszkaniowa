package org.example.commonwealth.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.commonwealth.dto.request.auth.AuthRequest;
import org.example.commonwealth.dto.response.auth.AuthResponse;
import org.example.commonwealth.service.auth.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    @PostMapping
    public ResponseEntity<AuthResponse> loginUser(@Valid @RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.login(request.email(), request.password()));
    }
}
