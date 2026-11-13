package com.projectmanager.backend.exception;

public class TaskAccessDeniedException extends DomainAccessDeniedException {

    public TaskAccessDeniedException(String message) {
        super(message, "TASK_ACCESS_DENIED");
    }
}
