package com.projectmanager.backend.exception;

public class InvalidTaskPriorityException extends DomainValidationException {

    public InvalidTaskPriorityException(String priority) {
        super("Invalid task priority: '" + priority + "'. Allowed values are: LOW, MEDIUM, HIGH", "INVALID_TASK_PRIORITY");
    }
}
