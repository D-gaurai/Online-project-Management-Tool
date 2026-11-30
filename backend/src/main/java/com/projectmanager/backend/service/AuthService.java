package com.projectmanager.backend.service;

import com.projectmanager.backend.dto.AuthResponse;
import com.projectmanager.backend.dto.LoginRequest;
import com.projectmanager.backend.dto.RegisterRequest;

/**
 * [Student Academic Note - Interface-Based Abstraction for Authentication]:
 * This interface establishes the service contract for user registration and JWT authentication.
 *
 * Viva / Architectural Concepts:
 * 1. Separation of Concerns: Decouples authentication contracts from Spring Security infrastructure.
 * 2. Swappable Implementation: We can switch from database/JWT authentication to OAuth2, LDAP,
 *    or Keycloak simply by providing a new implementation of `AuthService` without changing `AuthController`.
 * 3. Contract Clarity: Exposes only registration and login operations with type-safe DTOs.
 */
public interface AuthService {

    // Registers a new user account, encodes password, and returns a JWT auth response
    AuthResponse register(RegisterRequest request);

    // Authenticates user credentials via Spring Security and issues a signed JWT token
    AuthResponse login(LoginRequest request);
}
