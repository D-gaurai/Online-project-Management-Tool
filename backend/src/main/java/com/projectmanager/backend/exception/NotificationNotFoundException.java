package com.projectmanager.backend.exception;

public class NotificationNotFoundException extends DomainNotFoundException {

    public NotificationNotFoundException(Long id) {
        super("Notification not found with id: " + id, "NOTIFICATION_NOT_FOUND");
    }
}
