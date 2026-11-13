package com.projectmanager.backend.exception;

public class TaskNotFoundException extends DomainNotFoundException {

    public TaskNotFoundException(Long id) {
        super("Task not found with id: " + id, "TASK_NOT_FOUND");
    }

    public TaskNotFoundException(String message) {
        super(message, "TASK_NOT_FOUND");
    }
}
