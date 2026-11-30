package com.projectmanager.backend.service.impl;

import com.projectmanager.backend.dto.ChangePasswordRequest;
import com.projectmanager.backend.dto.UpdateProfileRequest;
import com.projectmanager.backend.dto.UserResponse;
import com.projectmanager.backend.entity.Role;
import com.projectmanager.backend.entity.User;
import com.projectmanager.backend.exception.InsufficientRoleException;
import com.projectmanager.backend.exception.InvalidCredentialsException;
import com.projectmanager.backend.exception.SelfDeactivationException;
import com.projectmanager.backend.exception.UserNotFoundException;
import com.projectmanager.backend.repository.UserRepository;
import com.projectmanager.backend.security.CurrentUserProvider;
import com.projectmanager.backend.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Concrete implementation of the UserService interface.
 * Implements user profile management, password updates, and role-based activation.
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserProvider currentUserProvider;

    public UserServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           CurrentUserProvider currentUserProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getMyProfile() {
        return toResponse(currentUserProvider.getCurrentUser());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        User currentUser = currentUserProvider.getCurrentUser();
        if (currentUser.getRole() == Role.MEMBER) {
            throw new InsufficientRoleException("Only managers and admins can view the user list");
        }
        return userRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public UserResponse updateMyProfile(UpdateProfileRequest request) {
        User currentUser = currentUserProvider.getCurrentUser();
        currentUser.setName(request.getName().trim());
        userRepository.save(currentUser);
        return toResponse(currentUser);
    }

    @Override
    @Transactional
    public void changeMyPassword(ChangePasswordRequest request) {
        User currentUser = currentUserProvider.getCurrentUser();

        // Verify current password hash
        if (!passwordEncoder.matches(request.getCurrentPassword(), currentUser.getPassword())) {
            throw new InvalidCredentialsException("Current password is incorrect");
        }

        currentUser.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(currentUser);
    }

    @Override
    @Transactional
    public UserResponse setUserActive(Long userId, boolean active) {
        User currentUser = currentUserProvider.getCurrentUser();
        if (currentUser.getRole() != Role.ADMIN) {
            throw new InsufficientRoleException("Only admins can activate or deactivate accounts");
        }
        // Prevent an admin from deactivating their own account
        if (currentUser.getId().equals(userId)) {
            throw new SelfDeactivationException();
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        user.setActive(active);
        userRepository.save(user);
        return toResponse(user);
    }

    // Convert JPA entity to UserResponse DTO to hide sensitive fields like password hashes
    private UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .active(user.isActive())
                .build();
    }
}
