package com.projectmanager.backend.service;

import com.projectmanager.backend.dto.ChangePasswordRequest;
import com.projectmanager.backend.dto.UpdateProfileRequest;
import com.projectmanager.backend.dto.UserResponse;

import java.util.List;

/**
 * Service interface for user profile and account management.
 * Defines business operations and access boundaries for user entities.
 */
public interface UserService {

    // Retrieves the profile details of the currently authenticated user
    UserResponse getMyProfile();

    // Retrieves all registered users in the system (Restricted to MANAGER / ADMIN)
    List<UserResponse> getAllUsers();

    // Updates editable profile fields (name) for the logged-in user
    UserResponse updateMyProfile(UpdateProfileRequest request);

    // Changes the user's password after verifying their current password
    void changeMyPassword(ChangePasswordRequest request);

    // Activates or deactivates an account (Restricted to ADMIN; prevents self-lockout)
    UserResponse setUserActive(Long userId, boolean active);
}
