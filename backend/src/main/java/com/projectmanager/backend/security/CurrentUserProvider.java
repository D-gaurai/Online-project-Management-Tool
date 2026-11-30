package com.projectmanager.backend.security;

import com.projectmanager.backend.entity.User;

/**
 * Interface contract for retrieving the currently authenticated user from SecurityContext.
 * Follows interface-based abstraction across security components.
 */
public interface CurrentUserProvider {

    User getCurrentUser();
}
