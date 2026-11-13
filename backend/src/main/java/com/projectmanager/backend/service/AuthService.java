package com.projectmanager.backend.service;

import com.projectmanager.backend.dto.AuthResponse;
import com.projectmanager.backend.dto.LoginRequest;
import com.projectmanager.backend.dto.RegisterRequest;

/**
 * Interface contract for authentication and user onboarding operations.
 * Demonstrates interface-based abstraction for loose coupling.
 */
public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
