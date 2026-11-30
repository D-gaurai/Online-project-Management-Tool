package com.projectmanager.backend.exception;

import org.springframework.http.HttpStatus;

/**
 * [Student Academic Note - Domain-Driven Exception Architecture]:
 * Abstract root of our custom domain exception hierarchy.
 *
 * Why we created this instead of using generic Exception / RuntimeException:
 * 1. Specificity: In good OOP design, errors should represent exact domain failures
 *    (e.g., ProjectNotFound, DuplicateMember) rather than ambiguous general exceptions.
 * 2. Status & Code Mapping: Each domain exception encapsulates its own HTTP Status
 *    and a machine-readable errorCode (e.g. "PROJECT_NOT_FOUND", "USER_ALREADY_EXISTS").
 * 3. Clean API Response: The GlobalExceptionHandler can inspect these fields directly
 *    and format standard REST error JSONs without messy if-else checks.
 */
public abstract class DomainException extends RuntimeException {

    private final HttpStatus status;
    private final String errorCode;

    // Constructor with message, HTTP status, and domain error code
    protected DomainException(String message, HttpStatus status, String errorCode) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }

    // Constructor with cause chaining (preserves original root cause for debugging)
    protected DomainException(String message, Throwable cause, HttpStatus status, String errorCode) {
        super(message, cause);
        this.status = status;
        this.errorCode = errorCode;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
