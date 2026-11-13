package com.projectmanager.backend.exception;

public class InvalidRoleException extends DomainValidationException {

    public InvalidRoleException(String role) {
        super("Invalid user role: '" + role + "'. Allowed values are: ADMIN, MANAGER, MEMBER", "INVALID_ROLE");
    }
}
