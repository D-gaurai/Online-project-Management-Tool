package com.projectmanager.backend.exception;

public class ProjectAccessDeniedException extends DomainAccessDeniedException {

    public ProjectAccessDeniedException(String message) {
        super(message, "PROJECT_ACCESS_DENIED");
    }
}
