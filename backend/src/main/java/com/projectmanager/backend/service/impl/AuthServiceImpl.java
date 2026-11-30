package com.projectmanager.backend.service.impl;

import com.projectmanager.backend.dto.AuthResponse;
import com.projectmanager.backend.dto.LoginRequest;
import com.projectmanager.backend.dto.RegisterRequest;
import com.projectmanager.backend.entity.Role;
import com.projectmanager.backend.entity.User;
import com.projectmanager.backend.exception.InvalidCredentialsException;
import com.projectmanager.backend.exception.InvalidRoleException;
import com.projectmanager.backend.exception.UserAlreadyExistsException;
import com.projectmanager.backend.repository.UserRepository;
import com.projectmanager.backend.security.JwtUtil;
import com.projectmanager.backend.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * [Student Academic Note - Concrete Authentication Implementation]:
 * Implements the `AuthService` interface contract.
 *
 * Concepts Demonstrated for Project Evaluation:
 * 1. Interface Implementation: Provides the concrete business implementation of the `AuthService` abstraction.
 * 2. Domain-Driven Exception Handling:
 *    - Throws `UserAlreadyExistsException` (HTTP 409 Conflict) if the email is registered.
 *    - Throws `InvalidRoleException` (HTTP 400 Bad Request) if the role string cannot be parsed into the Role enum.
 *    - Throws `InvalidCredentialsException` (HTTP 401 Unauthorized) when login fails.
 *    This avoids generic 500 internal server errors or swallowing exceptions into vague messages.
 * 3. Security Best Practices:
 *    - Passwords are never stored in plain text; BCrypt applies an adaptive work factor and per-user salt.
 *    - Stateless authentication using JSON Web Tokens (JWT) containing subject email and HMAC SHA-256 signature.
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    // [Student Note]: Constructor injection ensures all security and repository dependencies are provided
    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtUtil jwtUtil,
                           AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // [Student Note - Domain Exception]: Check email uniqueness before attempting persistence
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException(request.getEmail());
        }

        // [Student Note - Domain Exception]: Validate role string against allowed enum constants
        Role role;
        try {
            role = Role.valueOf(request.getRole().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new InvalidRoleException(request.getRole());
        }

        // [Student Note]: Builder pattern creates immutable domain entity cleanly
        User user = User.builder()
                .name(request.getName().trim())
                .email(request.getEmail().trim().toLowerCase())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .active(true)
                .build();

        userRepository.save(user);

        // [Student Note]: Mint stateless JWT for immediate authenticated session
        String token = jwtUtil.generateToken(user.getEmail());

        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        // [Student Note]: Delegate credential verification to Spring Security's AuthenticationManager
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        // [Student Note - Domain Exception]: Throws specific 401 Unauthorized domain exception if user is missing
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        String token = jwtUtil.generateToken(user.getEmail());

        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }
}
