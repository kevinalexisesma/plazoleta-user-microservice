package com.pragma.plazoleta.user.model.exception;

public enum ErrorMessage {

    REQUIRED_FIELD("%s is required"),
    EMAIL_ALREADY_EXISTS("This email is already registered"),
    IDENTITY_DOCUMENT_ALREADY_EXISTS("This identity document is already registered"),
    EMAIL_INVALID_FORMAT("Incorrect email structure"),
    CELLPHONE_INVALID_FORMAT("The phone number must not be longer than 13 characters and must consist only of " +
            "digits and an optional +"),
    IDENTITY_DOCUMENT_INVALID_FORMAT("The identity document number must consist solely of numbers"),
    PASSWORD_TOO_LONG("The password must not exceed %s bytes"),
    ROLE_NOT_CONFIGURED("Role %s is not configured"),
    USER_UNDERAGE("The user must be at least %s years old"),
    USER_NOT_FOUND("User %s not found"),
    USER_IS_NOT_RESTAURANT_OWNER("User %s is not the owner of restaurant %s"),
    RESTAURANT_NOT_FOUND("Restaurant %s does not exist"),
    FOOD_COURT_SERVICE_UNAVAILABLE("The food court service is not available"),
    INVALID_CREDENTIALS("Invalid credentials");

    private final String template;

    ErrorMessage(String template) {
        this.template = template;
    }

    public String format(Object... args) {
        return String.format(template, args);
    }
}
