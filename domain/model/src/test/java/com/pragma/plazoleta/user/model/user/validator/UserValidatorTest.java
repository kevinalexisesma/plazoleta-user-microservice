package com.pragma.plazoleta.user.model.user.validator;

import com.pragma.plazoleta.user.model.exception.DomainValidationException;
import com.pragma.plazoleta.user.model.user.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserValidatorTest {

    private static final String BLANK = "   ";
    private static final int LEGAL_AGE = 18;
    private static final String EMAIL_FORMAT_MESSAGE = "Incorrect email structure";
    private static final String CELL_PHONE_FORMAT_MESSAGE = "The phone number must not be longer than 13 characters "
            + "and must consist only of digits and an optional +";
    private static final String IDENTITY_DOCUMENT_FORMAT_MESSAGE =
            "The identity document number must consist solely of numbers";
    private static final String UNDERAGE_MESSAGE = "The user must be at least 18 years old";

    private static User validUser() {
        return User.builder()
                .name("Ana")
                .lastName("Diaz")
                .identityDocument("1090123456")
                .cellPhone("+573005698325")
                .birthDate(LocalDate.now().minusYears(30))
                .email("ana.diaz@mail.com")
                .password("secret123")
                .build();
    }

    private static void assertCommonFieldsAreAccepted(User user) {
        assertThatCode(() -> UserValidator.validateCommonFields(user))
                .doesNotThrowAnyException();
    }

    private static void assertCommonFieldsAreRejected(User user, String expectedMessage) {
        assertThatThrownBy(() -> UserValidator.validateCommonFields(user))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage(expectedMessage);
    }

    @Test
    void shouldNotThrowWhenAllCommonFieldsAreValid() {
        assertCommonFieldsAreAccepted(validUser());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = BLANK)
    void shouldThrowWhenNameIsMissing(String name) {
        User user = validUser().toBuilder()
                .name(name)
                .build();

        assertCommonFieldsAreRejected(user, "name is required");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = BLANK)
    void shouldThrowWhenLastNameIsMissing(String lastName) {
        User user = validUser().toBuilder()
                .lastName(lastName)
                .build();

        assertCommonFieldsAreRejected(user, "lastName is required");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = BLANK)
    void shouldThrowWhenIdentityDocumentIsMissing(String identityDocument) {
        User user = validUser().toBuilder()
                .identityDocument(identityDocument)
                .build();

        assertCommonFieldsAreRejected(user, "identityDocument is required");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = BLANK)
    void shouldThrowWhenCellPhoneIsMissing(String cellPhone) {
        User user = validUser().toBuilder()
                .cellPhone(cellPhone)
                .build();

        assertCommonFieldsAreRejected(user, "cellPhone is required");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = BLANK)
    void shouldThrowWhenEmailIsMissing(String email) {
        User user = validUser().toBuilder()
                .email(email)
                .build();

        assertCommonFieldsAreRejected(user, "email is required");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = BLANK)
    void shouldThrowWhenPasswordIsMissing(String password) {
        User user = validUser().toBuilder()
                .password(password)
                .build();

        assertCommonFieldsAreRejected(user, "password is required");
    }

    @ParameterizedTest
    @ValueSource(strings = {"ana.diaz_mail.com", "@mail.com", "ana@mail", "ana@mail.c", "ana diaz@mail.com"})
    void shouldThrowWhenEmailHasInvalidFormat(String email) {
        User user = validUser().toBuilder()
                .email(email)
                .build();

        assertCommonFieldsAreRejected(user, EMAIL_FORMAT_MESSAGE);
    }

    @ParameterizedTest
    @ValueSource(strings = {"ana@mail.co", "ana.diaz+promo@mail.com", "ana@sub.mail.com"})
    void shouldNotThrowWhenEmailHasValidFormat(String email) {
        User user = validUser().toBuilder()
                .email(email)
                .build();

        assertCommonFieldsAreAccepted(user);
    }

    @ParameterizedTest
    @ValueSource(strings = {"+5730056983251", "12345678901234", "300569832a", "57+3005698325", "+"})
    void shouldThrowWhenCellPhoneHasInvalidFormat(String cellPhone) {
        User user = validUser().toBuilder()
                .cellPhone(cellPhone)
                .build();

        assertCommonFieldsAreRejected(user, CELL_PHONE_FORMAT_MESSAGE);
    }

    @ParameterizedTest
    @ValueSource(strings = {"573005698325", "+573005698325", "1234567890123"})
    void shouldNotThrowWhenCellPhoneHasValidFormat(String cellPhone) {
        User user = validUser().toBuilder()
                .cellPhone(cellPhone)
                .build();

        assertCommonFieldsAreAccepted(user);
    }

    @ParameterizedTest
    @ValueSource(strings = {"1090ABC456", "1.090.123.456", "1090 123456"})
    void shouldThrowWhenIdentityDocumentHasInvalidFormat(String identityDocument) {
        User user = validUser().toBuilder()
                .identityDocument(identityDocument)
                .build();

        assertCommonFieldsAreRejected(user, IDENTITY_DOCUMENT_FORMAT_MESSAGE);
    }

    @ParameterizedTest
    @ValueSource(strings = {"1", "123456789012345678901234567890"})
    void shouldNotThrowWhenIdentityDocumentHasOnlyDigits(String identityDocument) {
        User user = validUser().toBuilder()
                .identityDocument(identityDocument)
                .build();

        assertCommonFieldsAreAccepted(user);
    }

    @Test
    void shouldNotThrowWhenCredentialsArePresent() {
        assertThatCode(() -> UserValidator.validateCredentials("ana.diaz@mail.com", "secret123"))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = BLANK)
    void shouldThrowWhenCredentialsEmailIsMissing(String email) {
        assertThatThrownBy(() -> UserValidator.validateCredentials(email, "secret123"))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("email is required");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = BLANK)
    void shouldThrowWhenCredentialsPasswordIsMissing(String password) {
        assertThatThrownBy(() -> UserValidator.validateCredentials("ana.diaz@mail.com", password))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("password is required");
    }

    @Test
    void shouldNotThrowWhenRestaurantIdIsPresent() {
        assertThatCode(() -> UserValidator.validateRestaurantId(1L))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldThrowWhenRestaurantIdIsNull() {
        assertThatThrownBy(() -> UserValidator.validateRestaurantId(null))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("restaurantId is required");
    }

    @Test
    void shouldThrowWhenBirthDateIsNull() {
        assertThatThrownBy(() -> UserValidator.validateLegalAge(null))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("birthDate is required");
    }

    @Test
    void shouldNotThrowWhenUserTurnsEighteenToday() {
        LocalDate birthDate = LocalDate.now().minusYears(LEGAL_AGE);

        assertThatCode(() -> UserValidator.validateLegalAge(birthDate))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldThrowWhenUserTurnsEighteenTomorrow() {
        LocalDate birthDate = LocalDate.now().minusYears(LEGAL_AGE).plusDays(1);

        assertThatThrownBy(() -> UserValidator.validateLegalAge(birthDate))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage(UNDERAGE_MESSAGE);
    }

    @Test
    void shouldThrowWhenBirthDateIsInTheFuture() {
        LocalDate birthDate = LocalDate.now().plusDays(1);

        assertThatThrownBy(() -> UserValidator.validateLegalAge(birthDate))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage(UNDERAGE_MESSAGE);
    }
}
