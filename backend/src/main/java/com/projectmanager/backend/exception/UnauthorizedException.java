package com.projectmanager.backend.exception;

public class UnauthorizedException extends DomainAccessDeniedException {

    public UnauthorizedException(String message) {
        super(message, "ACCESS_DENIED");
    }

    public UnauthorizedException(String message, String errorCode) {
        super(message, errorCode);
    }
}
