package com.projectmanager.backend.exception;

import org.springframework.http.HttpStatus;

public class DatabaseStreamException extends DomainException {

    public DatabaseStreamException(String message, Throwable cause) {
        super(message, cause, HttpStatus.INTERNAL_SERVER_ERROR, "DATABASE_STREAM_FAILED");
    }

    public DatabaseStreamException(String message) {
        super(message, HttpStatus.INTERNAL_SERVER_ERROR, "DATABASE_STREAM_FAILED");
    }
}
