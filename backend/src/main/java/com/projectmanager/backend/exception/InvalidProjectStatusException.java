package com.projectmanager.backend.exception;

public class InvalidProjectStatusException extends DomainValidationException {

    public InvalidProjectStatusException(String status) {
        super("Invalid project status: '" + status + "'. Allowed values are: ACTIVE, COMPLETED, ON_HOLD", "INVALID_PROJECT_STATUS");
    }
}
