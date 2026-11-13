package com.projectmanager.backend.service;

import com.projectmanager.backend.dto.ChangePasswordRequest;
import com.projectmanager.backend.dto.UpdateProfileRequest;
import com.projectmanager.backend.dto.UserResponse;

import java.util.List;

/**
 * Interface contract for user management and profile operations.
 * Demonstrates interface-based abstraction.
 */
public interface UserService {

    UserResponse getMyProfile();

    List<UserResponse> getAllUsers();

    UserResponse updateMyProfile(UpdateProfileRequest request);

    void changeMyPassword(ChangePasswordRequest request);

    UserResponse setUserActive(Long userId, boolean active);
}
