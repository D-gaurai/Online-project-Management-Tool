package com.projectmanager.backend.exception;

public class ResourceNotFoundException extends DomainNotFoundException {

    public ResourceNotFoundException(String message) {
        super(message, "RESOURCE_NOT_FOUND");
    }

    public ResourceNotFoundException(String message, String errorCode) {
        super(message, errorCode);
    }
}
