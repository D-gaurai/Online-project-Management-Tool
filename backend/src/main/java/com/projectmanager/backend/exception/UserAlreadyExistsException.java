package com.projectmanager.backend.exception;

public class UserAlreadyExistsException extends DuplicateResourceException {

    public UserAlreadyExistsException(String email) {
        super("An account with email '" + email + "' already exists", "USER_ALREADY_EXISTS");
    }
}
