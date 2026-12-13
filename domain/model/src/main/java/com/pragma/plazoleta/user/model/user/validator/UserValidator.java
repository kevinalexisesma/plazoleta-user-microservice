package com.pragma.plazoleta.user.model.user.validator;

import com.pragma.plazoleta.user.model.exception.DomainValidationException;
import com.pragma.plazoleta.user.model.exception.ErrorMessage;
import com.pragma.plazoleta.user.model.user.User;

import java.time.LocalDate;
import java.time.Period;
import java.util.regex.Pattern;

public final class UserValidator {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern CELL_PHONE_PATTERN = Pattern.compile("^(?=.{1,13}$)\\+?\\d+$");
    private static final Pattern IDENTITY_DOCUMENT_PATTERN = Pattern.compile("^\\d+$");
    private static final int MIN_LEGAL_AGE = 18;

    private UserValidator() {}

    public static void validateCommonFields(User user) {
        validateRequired("name", user.getName());
        validateRequired("lastName", user.getLastName());
        validateRequired("identityDocument", user.getIdentityDocument());
        validateRequired("cellPhone", user.getCellPhone());
        validateRequired("email", user.getEmail());
        validateRequired("password", user.getPassword());

        validateEmailFormat(user.getEmail());
        validateCellPhoneFormat(user.getCellPhone());
        validateIdentityDocumentFormat(user.getIdentityDocument());
    }

    public static void validateCredentials(String email, String password) {
        validateRequired("email", email);
        validateRequired("password", password);
    }

    public static void validateLegalAge(LocalDate birthDate) {
        if (birthDate == null) {
            throw new DomainValidationException(ErrorMessage.REQUIRED_FIELD.format("birthDate"));
        }
        if (Period.between(birthDate, LocalDate.now()).getYears() < MIN_LEGAL_AGE) {
            throw new DomainValidationException(ErrorMessage.USER_UNDERAGE.format(MIN_LEGAL_AGE));
        }
    }

    public static void validateRestaurantId(Long restaurantId) {
        if (restaurantId == null) {
            throw new DomainValidationException(ErrorMessage.REQUIRED_FIELD.format("restaurantId"));
        }
    }

    private static void validateRequired(String fieldName, String field) {
        if (field == null || field.isBlank()) {
            throw new DomainValidationException(ErrorMessage.REQUIRED_FIELD.format(fieldName));
        }
    }

    private static void validateEmailFormat(String email) {
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new DomainValidationException(ErrorMessage.EMAIL_INVALID_FORMAT.format());
        }
    }

    private static void validateCellPhoneFormat(String cellPhone) {
        if (!CELL_PHONE_PATTERN.matcher(cellPhone).matches()) {
            throw new DomainValidationException(ErrorMessage.CELLPHONE_INVALID_FORMAT.format());
        }
    }

    private static void validateIdentityDocumentFormat(String identityDocument) {
        if (!IDENTITY_DOCUMENT_PATTERN.matcher(identityDocument).matches()) {
            throw new DomainValidationException(ErrorMessage.IDENTITY_DOCUMENT_INVALID_FORMAT.format());
        }
    }
}
