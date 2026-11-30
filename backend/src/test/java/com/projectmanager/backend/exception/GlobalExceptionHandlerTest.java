package com.projectmanager.backend.exception;

import com.projectmanager.backend.dto.ApiError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for GlobalExceptionHandler.
 * Verifies that strongly typed domain exceptions translate to standardized HTTP error responses.
 */
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    @DisplayName("Should translate ProjectNotFoundException to HTTP 404 with structured ApiError")
    void testHandleProjectNotFound() {
        ProjectNotFoundException ex = new ProjectNotFoundException(42L);

        ResponseEntity<ApiError> response = exceptionHandler.handleDomainNotFound(ex);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().getStatus());
        assertEquals("PROJECT_NOT_FOUND", response.getBody().getErrorCode());
        assertTrue(response.getBody().getMessage().contains("42"));
    }

    @Test
    @DisplayName("Should translate TaskNotFoundException to HTTP 404 with structured ApiError")
    void testHandleTaskNotFound() {
        TaskNotFoundException ex = new TaskNotFoundException(101L);

        ResponseEntity<ApiError> response = exceptionHandler.handleDomainNotFound(ex);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("TASK_NOT_FOUND", response.getBody().getErrorCode());
    }

    @Test
    @DisplayName("Should translate ProjectAccessDeniedException to HTTP 403 Forbidden")
    void testHandleAccessDenied() {
        ProjectAccessDeniedException ex = new ProjectAccessDeniedException("Members cannot create projects");

        ResponseEntity<ApiError> response = exceptionHandler.handleDomainAccessDenied(ex);

        assertNotNull(response);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals(403, response.getBody().getStatus());
        assertEquals("PROJECT_ACCESS_DENIED", response.getBody().getErrorCode());
    }

    @Test
    @DisplayName("Should translate DuplicateProjectMemberException to HTTP 409 Conflict")
    void testHandleDuplicateMember() {
        DuplicateProjectMemberException ex = new DuplicateProjectMemberException("User is already a member");

        ResponseEntity<ApiError> response = exceptionHandler.handleDuplicateResource(ex);

        assertNotNull(response);
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(409, response.getBody().getStatus());
        assertEquals("DUPLICATE_PROJECT_MEMBER", response.getBody().getErrorCode());
    }

    @Test
    @DisplayName("Should translate InvalidTaskStatusException to HTTP 400 Bad Request")
    void testHandleInvalidTaskStatus() {
        InvalidTaskStatusException ex = new InvalidTaskStatusException("UNKNOWN_STATUS");

        ResponseEntity<ApiError> response = exceptionHandler.handleDomainValidation(ex);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(400, response.getBody().getStatus());
        assertEquals("INVALID_TASK_STATUS", response.getBody().getErrorCode());
    }
}
