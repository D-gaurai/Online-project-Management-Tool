package com.projectmanager.backend.exception;

import org.springframework.http.HttpStatus;

/**
 * Base exception for domain access control and authorization violations (HTTP 403).
 */
public abstract class DomainAccessDeniedException extends DomainException {

    protected DomainAccessDeniedException(String message, String errorCode) {
        super(message, HttpStatus.FORBIDDEN, errorCode);
    }
}
