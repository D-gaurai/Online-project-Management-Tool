package com.projectmanager.backend.exception;

public class InvalidTaskStatusException extends DomainValidationException {

    public InvalidTaskStatusException(String status) {
        super("Invalid task status: '" + status + "'. Allowed values are: TODO, IN_PROGRESS, COMPLETED", "INVALID_TASK_STATUS");
    }
}
