package com.projectmanager.backend.exception;

public class BadRequestException extends DomainValidationException {

    public BadRequestException(String message) {
        super(message, "BAD_REQUEST");
    }

    public BadRequestException(String message, String errorCode) {
        super(message, errorCode);
    }
}
