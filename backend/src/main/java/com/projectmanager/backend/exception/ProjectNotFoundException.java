package com.projectmanager.backend.exception;

public class ProjectNotFoundException extends DomainNotFoundException {

    public ProjectNotFoundException(Long id) {
        super("Project not found with id: " + id, "PROJECT_NOT_FOUND");
    }

    public ProjectNotFoundException(String message) {
        super(message, "PROJECT_NOT_FOUND");
    }
}
