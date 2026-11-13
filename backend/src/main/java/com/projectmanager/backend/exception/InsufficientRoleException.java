package com.projectmanager.backend.exception;

public class InsufficientRoleException extends DomainAccessDeniedException {

    public InsufficientRoleException(String message) {
        super(message, "INSUFFICIENT_ROLE_PERMISSIONS");
    }
}
