package com.projectmanager.backend.exception;

import org.springframework.http.HttpStatus;

public class AccountDeactivatedException extends DomainException {

    public AccountDeactivatedException(String message) {
        super(message, HttpStatus.FORBIDDEN, "ACCOUNT_DEACTIVATED");
    }
}
