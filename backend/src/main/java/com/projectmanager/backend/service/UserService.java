package com.projectmanager.backend.service;

import com.projectmanager.backend.dto.ChangePasswordRequest;
import com.projectmanager.backend.dto.UpdateProfileRequest;
import com.projectmanager.backend.dto.UserResponse;

import java.util.List;

/**
 * [Student Academic Note - Interface-Based Abstraction for User Management]:
 * This interface defines the contract for all user-related business operations.
 *
 * Why I used an interface here:
 * 1. Abstraction & Decoupling: Controllers depend strictly on `UserService`, not on `UserServiceImpl`.
 *    This allows changing business logic, caching layers, or identity providers without affecting API controllers.
 * 2. Role-Based Access Enforcement: Clear contracts make it easy to enforce role boundaries (e.g. only Admins
 *    can activate/deactivate accounts, only Managers/Admins can view member lists).
 * 3. Mockability in Unit Testing: We can easily mock `UserService` using Mockito during controller tests
 *    without spinning up real database connections or user registries.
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
