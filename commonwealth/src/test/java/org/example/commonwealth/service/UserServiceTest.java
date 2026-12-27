package org.example.commonwealth.service;

import org.example.commonwealth.dto.request.user.PasswordChangeRequest;
import org.example.commonwealth.dto.request.user.UserRequest;
import org.example.commonwealth.entity.User;
import org.example.commonwealth.entity.enums.UserRole;
import org.example.commonwealth.exception.BadRequestException;
import org.example.commonwealth.exception.ConflictException;
import org.example.commonwealth.mapper.UserMapper;
import org.example.commonwealth.repository.*;
import org.example.commonwealth.service.auth.SecurityService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private PasswordEncoder passwordEncoder;
    @Mock private UserRepository userRepository;
    @Mock private ApartmentRepository apartmentRepository;
    @Mock private DocumentRepository documentRepository;
    @Mock private PaymentRepository paymentRepository;
    @Mock private IssueRepository issueRepository;
    @Mock private IssueReplyRepository issueReplyRepository;
    @Mock private NotificationRepository notificationRepository;
    @Mock private UserMapper userMapper;
    @Mock private NotificationService notificationService;
    @Spy private SecurityService securityService = new SecurityService();

    @InjectMocks private UserService userService;

    private final User user = User.builder().id(2L).email("user@example.com").passwordHash("hash").roles(Set.of(UserRole.ROLE_USER)).build();

    @Test
    void cannotRegisterWithTakenEmail() {
        when(userRepository.existsByEmail("user@example.com")).thenReturn(true);

        UserRequest request = new UserRequest("Jan", "Nowak", "user@example.com", "500100200", "haslo1234");

        assertThrows(ConflictException.class, () -> userService.registerUser(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void cannotChangePasswordWithWrongOldPassword() {
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("zle-haslo", "hash")).thenReturn(false);

        PasswordChangeRequest request = new PasswordChangeRequest("zle-haslo", "nowehaslo1");

        assertThrows(BadRequestException.class, () -> userService.changePassword(user.getEmail(), request));
        assertEquals("hash", user.getPasswordHash());
    }

    @Test
    void cannotDeleteUserWithApartment() {
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(apartmentRepository.existsByOwner(user)).thenReturn(true);

        assertThrows(ConflictException.class, () -> userService.deleteUser(2L));
        verify(userRepository, never()).delete(any());
    }
}
