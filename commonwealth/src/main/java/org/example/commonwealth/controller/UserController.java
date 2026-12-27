package org.example.commonwealth.controller;

import jakarta.validation.Valid;
import org.example.commonwealth.dto.request.user.PasswordChangeRequest;
import org.example.commonwealth.dto.request.user.UserRequest;
import org.example.commonwealth.dto.request.user.UserUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.example.commonwealth.dto.response.user.UserResponse;
import org.example.commonwealth.dto.response.user.UserSummaryResponse;
import org.example.commonwealth.entity.enums.UserRole;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.example.commonwealth.service.UserService;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor

public class UserController {
    private final UserService userService;

    @PostMapping
    public ResponseEntity<UserResponse> registerUser(@Valid @RequestBody UserRequest request) {
        UserResponse response = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateMyProfile(@Valid @RequestBody UserUpdateRequest request,
                                                        Principal principal) {
        return ResponseEntity.ok(userService.updateProfile(principal.getName(), request));
    }

    @PatchMapping("/me/password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody PasswordChangeRequest request,
                                               Principal principal) {
        userService.changePassword(principal.getName(), request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<UserSummaryResponse>> getUsers(@RequestParam(required = false) UserRole role) {
        return ResponseEntity.ok(userService.getFilteredUsers(role));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long userId) {
        userService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUserProfile(@PathVariable Long userId,
                                                       Principal principal) {
        return ResponseEntity.ok(userService.getUserProfile(userId, principal.getName()));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMyProfile(Principal principal) {
        return ResponseEntity.ok(userService.getUserProfile(null, principal.getName()));
    }

}
