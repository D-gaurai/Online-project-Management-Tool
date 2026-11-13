package com.projectmanager.backend.exception;

import org.springframework.http.HttpStatus;

/**
 * Base exception for domain validation and business rule check violations (HTTP 400).
 */
public abstract class DomainValidationException extends DomainException {

    protected DomainValidationException(String message, String errorCode) {
        super(message, HttpStatus.BAD_REQUEST, errorCode);
    }

    protected DomainValidationException(String message, HttpStatus status, String errorCode) {
        super(message, status, errorCode);
    }
}
