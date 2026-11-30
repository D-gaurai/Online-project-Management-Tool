package com.projectmanager.backend.service;

import com.projectmanager.backend.dto.AuthResponse;
import com.projectmanager.backend.dto.LoginRequest;
import com.projectmanager.backend.dto.RegisterRequest;

/**
 * Service interface for authentication and user registration.
 * Decouples controller from authentication provider and token generation logic.
 */
public interface AuthService {

    // Registers a new user account, encodes password, and returns a JWT auth response
    AuthResponse register(RegisterRequest request);

    // Authenticates user credentials via Spring Security and issues a signed JWT token
    AuthResponse login(LoginRequest request);
}
