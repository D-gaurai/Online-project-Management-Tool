package com.projectmanager.backend.exception;

public class DuplicateProjectMemberException extends DuplicateResourceException {

    public DuplicateProjectMemberException(String message) {
        super(message, "DUPLICATE_PROJECT_MEMBER");
    }
}
