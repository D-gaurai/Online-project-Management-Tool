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
 * [Student Academic Note - Concrete Service Implementation]:
 * This class implements the `UserService` interface contract.
 *
 * Key Architectural & OOP Concepts Demonstrated:
 * 1. Dependency Inversion: Spring injects dependencies via constructor injection,
 *    fostering loose coupling and immutability (all fields marked final).
 * 2. Domain-Specific Exception Signaling: Rather than throwing generic RuntimeException
 *    or raw HTTP status codes, we throw strongly-typed exceptions (`InsufficientRoleException`,
 *    `SelfDeactivationException`, `UserNotFoundException`, `InvalidCredentialsException`).
 * 3. Database Resource Optimization: Read-only queries use `@Transactional(readOnly = true)`
 *    to help Hibernate skip dirty checking and optimize JDBC connection allocation.
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserProvider currentUserProvider;

    // [Student Note]: Constructor-based dependency injection is preferred over field injection (@Autowired)
    // because it ensures components cannot be instantiated without required collaborators, making testing easier.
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
        // [Student Note]: Fetches the authenticated user from the SecurityContext
        return toResponse(currentUserProvider.getCurrentUser());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        User currentUser = currentUserProvider.getCurrentUser();
        // [Student Note - Domain Exception]: Enforcing role authorization before running database queries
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

        // [Student Note - Security & Specific Exception]: Verifying password hash using BCrypt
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
        // [Student Note]: Only system administrators can toggle user active state
        if (currentUser.getRole() != Role.ADMIN) {
            throw new InsufficientRoleException("Only admins can activate or deactivate accounts");
        }
        // [Student Note - Business Domain Rule]: Prevent an admin from deactivating their own account (self-lockout)
        if (currentUser.getId().equals(userId)) {
            throw new SelfDeactivationException();
        }

        // [Student Note - Domain-Specific Exception]: Throws 404 UserNotFoundException if ID does not exist
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        user.setActive(active);
        userRepository.save(user);
        return toResponse(user);
    }

    // [Student Note - Information Hiding / DTO Pattern]: Convert internal User JPA entity to UserResponse DTO
    // to prevent exposing sensitive fields like password hashes to clients.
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
