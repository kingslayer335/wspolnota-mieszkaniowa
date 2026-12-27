package org.example.commonwealth.service;

import jakarta.transaction.Transactional;
import org.example.commonwealth.dto.request.user.PasswordChangeRequest;
import org.example.commonwealth.dto.request.user.UserRequest;
import org.example.commonwealth.dto.request.user.UserUpdateRequest;
import org.example.commonwealth.dto.response.user.UserResponse;
import org.example.commonwealth.dto.response.user.UserSummaryResponse;
import org.example.commonwealth.entity.User;
import lombok.RequiredArgsConstructor;
import org.example.commonwealth.entity.enums.notification.NotificationType;
import org.example.commonwealth.entity.enums.UserRole;
import org.example.commonwealth.exception.BadRequestException;
import org.example.commonwealth.exception.ConflictException;
import org.example.commonwealth.exception.ResourceNotFoundException;
import org.example.commonwealth.mapper.UserMapper;
import org.example.commonwealth.service.auth.SecurityService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.example.commonwealth.repository.*;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final ApartmentRepository apartmentRepository;
    private final DocumentRepository documentRepository;
    private final PaymentRepository paymentRepository;
    private final IssueRepository issueRepository;
    private final IssueReplyRepository issueReplyRepository;
    private final NotificationRepository notificationRepository;
    private final UserMapper userMapper;
    private final NotificationService notificationService;
    private final SecurityService securityService;

    @Transactional
    public UserResponse registerUser(UserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("user.exists_by_email");
        }
        if (userRepository.existsByPhone(request.phone())) {
            throw new ConflictException("user.exists_by_phone");
        }
        User user = userMapper.toEntity(request);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRoles(Collections.singleton(UserRole.ROLE_USER));
        User saved = userRepository.save(user);
        return userMapper.toResponse(saved);
    }

    @Transactional
    public void deleteUser(Long userId) {
        User user = findUserById(userId);
        validateUserDeletion(user);
        notificationRepository.deleteByRecipient(user);
        userRepository.delete(user);
    }

    @Transactional
    public UserResponse updateProfile(String email, UserUpdateRequest request) {
        User user = findUserByEmail(email);
        if (!user.getPhone().equals(request.phone()) && userRepository.existsByPhone(request.phone())) {
            throw new ConflictException("user.exists_by_phone");
        }
        user.setName(request.name());
        user.setSurname(request.surname());
        user.setPhone(request.phone());
        userRepository.save(user);
        notificationService.sendNotification(user.getId(), NotificationType.USER_PROFILE_UPDATE, user.getId());
        return userMapper.toResponse(user);
    }

    @Transactional
    public void changePassword(String email, PasswordChangeRequest request) {
        User user = findUserByEmail(email);
        validatePasswordRestrictions(user, request);
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        notificationService.sendNotification(user.getId(), NotificationType.USER_PASSWORD_CHANGE, user.getId());
    }

    // fetchery

    public List<UserSummaryResponse> getFilteredUsers(UserRole role) {
        return userRepository.findByOptionalUserRole(role).stream()
                .map(userMapper::toSummaryResponse)
                .toList();
    }

    public UserResponse getUserProfile(Long userId, String email) {
        User currentUser = findUserByEmail(email);
        if (!securityService.isAdmin(currentUser)) {
            return userMapper.toResponse(currentUser);
        }
        User user = userId != null ? userRepository.findByOptionalUserId(userId) : currentUser;
        return userMapper.toResponse(user);
    }

    // walidacje

    public void validatePasswordRestrictions(User user, PasswordChangeRequest request) {
        if (!passwordEncoder.matches(request.oldPassword(), user.getPasswordHash())) {
            throw new BadRequestException("password.old_password_incorrect");
        }
        if (request.oldPassword().equals(request.newPassword())) {
            throw new BadRequestException("password.same_as_old");
        }
    }

    private void validateUserDeletion(User user) {
        if (securityService.isAdmin(user)) {
            throw new ConflictException("user.cannot_delete_admin");
        }
        if (apartmentRepository.existsByOwner(user) || documentRepository.existsByOwner(user) || paymentRepository.existsByPayer(user)
                || issueRepository.existsBySenderOrRecipient(user, user) || issueReplyRepository.existsByResponder(user)) {
            throw new ConflictException("user.has_related_data");
        }
    }

    // helpery

    public User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("user.not_exists_by_email"));
    }

    public User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("user.not_exists_by_id"));
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return findUserByEmail(email);
    }
}
