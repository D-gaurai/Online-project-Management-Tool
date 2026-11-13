package com.projectmanager.backend.exception;

public class SelfDeactivationException extends DomainValidationException {

    public SelfDeactivationException() {
        super("You cannot deactivate your own account", "SELF_DEACTIVATION_NOT_ALLOWED");
    }
}
