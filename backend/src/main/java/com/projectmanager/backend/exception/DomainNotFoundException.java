package com.projectmanager.backend.exception;

import org.springframework.http.HttpStatus;

/**
 * Base exception for domain entity lookup failures (HTTP 404).
 */
public abstract class DomainNotFoundException extends DomainException {

    protected DomainNotFoundException(String message, String errorCode) {
        super(message, HttpStatus.NOT_FOUND, errorCode);
    }
}
