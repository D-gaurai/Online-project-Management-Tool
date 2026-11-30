package com.projectmanager.backend.exception;

import com.projectmanager.backend.dto.ApiError;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * [Student Academic Note - Centralized Exception Handling]:
 * Uses Spring's @RestControllerAdvice to intercept all exceptions thrown by any Controller.
 *
 * Why this is implemented:
 * 1. Separation of Concerns: Controllers and Services don't need ugly try-catch blocks to return
 *    error responses. They simply throw domain exceptions, and this advice catches them.
 * 2. Specific Domain Handling: Each custom domain exception (NotFound, AccessDenied, Duplicate, Validation)
 *    is handled specifically with its appropriate HTTP code (404, 403, 409, 400).
 * 3. Consistent Error Structure: Converts all errors into our standard ApiError DTO with
 *    status, errorCode, message, timestamp, and details list.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // =========================================================================
    // 1. Domain Exceptions (Entity Not Found -> 404)
    // =========================================================================
    @ExceptionHandler(DomainNotFoundException.class)
    public ResponseEntity<ApiError> handleDomainNotFound(DomainNotFoundException ex) {
        log.warn("Domain lookup failed: [{}] {}", ex.getErrorCode(), ex.getMessage());
        ApiError error = ApiError.builder()
                .status(ex.getStatus().value())
                .errorCode(ex.getErrorCode())
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .build();
        return new ResponseEntity<>(error, ex.getStatus());
    }

    // =========================================================================
    // 2. Domain Access Violations (Forbidden -> 403)
    // =========================================================================
    @ExceptionHandler(DomainAccessDeniedException.class)
    public ResponseEntity<ApiError> handleDomainAccessDenied(DomainAccessDeniedException ex) {
        log.warn("Access denied: [{}] {}", ex.getErrorCode(), ex.getMessage());
        ApiError error = ApiError.builder()
                .status(ex.getStatus().value())
                .errorCode(ex.getErrorCode())
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .build();
        return new ResponseEntity<>(error, ex.getStatus());
    }

    // =========================================================================
    // 3. Domain Conflicts (Duplicate Resource -> 409)
    // =========================================================================
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiError> handleDuplicateResource(DuplicateResourceException ex) {
        log.warn("Conflict detected: [{}] {}", ex.getErrorCode(), ex.getMessage());
        ApiError error = ApiError.builder()
                .status(ex.getStatus().value())
                .errorCode(ex.getErrorCode())
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .build();
        return new ResponseEntity<>(error, ex.getStatus());
    }

    // =========================================================================
    // 4. Domain Validation Errors (Bad Request -> 400)
    // =========================================================================
    @ExceptionHandler(DomainValidationException.class)
    public ResponseEntity<ApiError> handleDomainValidation(DomainValidationException ex) {
        log.warn("Domain validation error: [{}] {}", ex.getErrorCode(), ex.getMessage());
        ApiError error = ApiError.builder()
                .status(ex.getStatus().value())
                .errorCode(ex.getErrorCode())
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .build();
        return new ResponseEntity<>(error, ex.getStatus());
    }

    // =========================================================================
    // 5. Catch-all for any other custom DomainException
    // =========================================================================
    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ApiError> handleGeneralDomainException(DomainException ex) {
        log.warn("General domain exception: [{}] {}", ex.getErrorCode(), ex.getMessage());
        ApiError error = ApiError.builder()
                .status(ex.getStatus().value())
                .errorCode(ex.getErrorCode())
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .build();
        return new ResponseEntity<>(error, ex.getStatus());
    }

    // =========================================================================
    // 6. Security Authentication Exceptions (Unauthorized -> 401, Deactivated -> 403)
    // =========================================================================
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiError> handleBadCredentials(BadCredentialsException ex) {
        ApiError error = ApiError.builder()
                .status(HttpStatus.UNAUTHORIZED.value())
                .errorCode("INVALID_CREDENTIALS")
                .message("Invalid email or password")
                .timestamp(LocalDateTime.now())
                .build();
        return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ApiError> handleDisabled(DisabledException ex) {
        ApiError error = ApiError.builder()
                .status(HttpStatus.FORBIDDEN.value())
                .errorCode("ACCOUNT_DEACTIVATED")
                .message("Your account has been deactivated. Please contact an admin.")
                .timestamp(LocalDateTime.now())
                .build();
        return new ResponseEntity<>(error, HttpStatus.FORBIDDEN);
    }

    // =========================================================================
    // 7. Jakarta Bean Validation Exceptions (@Valid on DTO fields)
    // =========================================================================
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.toList());

        ApiError error = ApiError.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .errorCode("VALIDATION_FAILED")
                .message("Validation failed for one or more fields")
                .timestamp(LocalDateTime.now())
                .details(details)
                .build();
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String message = String.format("Parameter '%s' should be of type %s",
                ex.getName(), ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "unknown");
        ApiError error = ApiError.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .errorCode("TYPE_MISMATCH")
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleMalformedJson(HttpMessageNotReadableException ex) {
        ApiError error = ApiError.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .errorCode("MALFORMED_JSON_REQUEST")
                .message("Malformed JSON body or invalid data format")
                .timestamp(LocalDateTime.now())
                .build();
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    // =========================================================================
    // 8. Database Specific Exceptions (Spring Data / JDBC)
    // =========================================================================
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        log.error("Database constraint violation: {}", ex.getMessage());
        ApiError error = ApiError.builder()
                .status(HttpStatus.CONFLICT.value())
                .errorCode("DATABASE_INTEGRITY_VIOLATION")
                .message("Database constraint violation: Foreign key or unique constraint failed.")
                .timestamp(LocalDateTime.now())
                .build();
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ApiError> handleDataAccessException(DataAccessException ex) {
        log.error("Database access error: {}", ex.getMessage(), ex);
        ApiError error = ApiError.builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .errorCode("DATABASE_ACCESS_ERROR")
                .message("A database error occurred while processing the request.")
                .timestamp(LocalDateTime.now())
                .build();
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // =========================================================================
    // 9. Fallback for Unexpected Errors (Safely logged with stack trace)
    // =========================================================================
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpectedException(Exception ex) {
        log.error("Unexpected unhandled exception: {}", ex.getMessage(), ex);
        ApiError error = ApiError.builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .errorCode("INTERNAL_SERVER_ERROR")
                .message("An unexpected error occurred. Please contact the administrator.")
                .timestamp(LocalDateTime.now())
                .build();
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
