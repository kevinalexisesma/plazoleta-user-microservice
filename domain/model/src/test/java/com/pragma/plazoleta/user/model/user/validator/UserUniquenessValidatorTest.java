package com.pragma.plazoleta.user.model.user.validator;

import com.pragma.plazoleta.user.model.exception.AlreadyExistsException;
import com.pragma.plazoleta.user.model.user.User;
import com.pragma.plazoleta.user.model.user.gateways.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserUniquenessValidatorTest {

    private static final String EMAIL = "ana.diaz@mail.com";
    private static final String IDENTITY_DOCUMENT = "1090123456";
    private static final User USER = User.builder()
            .email(EMAIL)
            .identityDocument(IDENTITY_DOCUMENT)
            .build();

    @Mock
    private UserRepository userRepository;

    @Test
    void shouldNotThrowWhenEmailAndIdentityDocumentAreNotRegistered() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(userRepository.existsByIdentityDocument(IDENTITY_DOCUMENT)).thenReturn(false);

        assertThatCode(() -> UserUniquenessValidator.validateIsNotRegistered(USER, userRepository))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldThrowWhenEmailIsAlreadyRegistered() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(USER));

        assertThatThrownBy(() -> UserUniquenessValidator.validateIsNotRegistered(USER, userRepository))
                .isInstanceOf(AlreadyExistsException.class)
                .hasMessage("This email is already registered");
    }

    @Test
    void shouldThrowWhenIdentityDocumentIsAlreadyRegistered() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(userRepository.existsByIdentityDocument(IDENTITY_DOCUMENT)).thenReturn(true);

        assertThatThrownBy(() -> UserUniquenessValidator.validateIsNotRegistered(USER, userRepository))
                .isInstanceOf(AlreadyExistsException.class)
                .hasMessage("This identity document is already registered");
    }
}
