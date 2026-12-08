package com.pragma.plazoleta.user.model.exception;

public class MissingConfigurationException extends DomainException {

    public MissingConfigurationException(String message) {
        super(message);
    }

    public MissingConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }
}
