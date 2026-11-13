package com.projectmanager.backend.exception;

public class UserNotFoundException extends DomainNotFoundException {

    public UserNotFoundException(Long id) {
        super("User not found with id: " + id, "USER_NOT_FOUND");
    }

    public UserNotFoundException(String message) {
        super(message, "USER_NOT_FOUND");
    }
}
