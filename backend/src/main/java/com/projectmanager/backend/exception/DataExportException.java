package com.projectmanager.backend.exception;

import org.springframework.http.HttpStatus;

public class DataExportException extends DomainException {

    public DataExportException(String message, Throwable cause) {
        super(message, cause, HttpStatus.INTERNAL_SERVER_ERROR, "DATA_EXPORT_FAILED");
    }

    public DataExportException(String message) {
        super(message, HttpStatus.INTERNAL_SERVER_ERROR, "DATA_EXPORT_FAILED");
    }
}
