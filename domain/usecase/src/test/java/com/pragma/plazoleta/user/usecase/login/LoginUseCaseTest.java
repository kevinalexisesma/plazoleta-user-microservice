package com.pragma.plazoleta.user.usecase.login;

import com.pragma.plazoleta.user.model.exception.DomainValidationException;
import com.pragma.plazoleta.user.model.exception.InvalidCredentialsException;
import com.pragma.plazoleta.user.model.role.Role;
import com.pragma.plazoleta.user.model.security.gateways.PasswordHasher;
import com.pragma.plazoleta.user.model.security.gateways.TokenGenerator;
import com.pragma.plazoleta.user.model.user.User;
import com.pragma.plazoleta.user.model.user.gateways.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginUseCaseTest {

    private static final String EMAIL = "ana.diaz@mail.com";
    private static final String RAW_PASSWORD = "secret123";
    private static final String HASHED_PASSWORD = "$2a$10$hashedSecret";
    private static final String TOKEN = "header.payload.signature";
    private static final String INVALID_CREDENTIALS_MESSAGE = "Invalid credentials";

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordHasher passwordHasher;

    @Mock
    private TokenGenerator tokenGenerator;

    @InjectMocks
    private LoginUseCase loginUseCase;

    private static User registeredUser() {
        return User.builder()
                .id(1L)
                .email(EMAIL)
                .password(HASHED_PASSWORD)
                .role(Role.OWNER)
                .build();
    }

    @Test
    void shouldReturnTokenGeneratedForTheUserWhenCredentialsAreValid() {
        User user = registeredUser();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(passwordHasher.isMatch(RAW_PASSWORD, HASHED_PASSWORD)).thenReturn(true);
        when(tokenGenerator.generate(user)).thenReturn(TOKEN);

        String token = loginUseCase.login(EMAIL, RAW_PASSWORD);

        assertThat(token).isEqualTo(TOKEN);
    }

    @Test
    void shouldThrowInvalidCredentialsWhenEmailIsNotRegistered() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> loginUseCase.login(EMAIL, RAW_PASSWORD))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage(INVALID_CREDENTIALS_MESSAGE);

        verifyNoInteractions(passwordHasher, tokenGenerator);
    }

    @Test
    void shouldThrowInvalidCredentialsWhenPasswordDoesNotMatch() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(registeredUser()));
        when(passwordHasher.isMatch(RAW_PASSWORD, HASHED_PASSWORD)).thenReturn(false);

        assertThatThrownBy(() -> loginUseCase.login(EMAIL, RAW_PASSWORD))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage(INVALID_CREDENTIALS_MESSAGE);

        verifyNoInteractions(tokenGenerator);
    }

    @Test
    void shouldThrowAndTouchNoDependencyWhenEmailIsMissing() {
        assertThatThrownBy(() -> loginUseCase.login(null, RAW_PASSWORD))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("email is required");

        verifyNoInteractions(userRepository, passwordHasher, tokenGenerator);
    }

    @Test
    void shouldThrowAndTouchNoDependencyWhenPasswordIsMissing() {
        assertThatThrownBy(() -> loginUseCase.login(EMAIL, " "))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("password is required");

        verifyNoInteractions(userRepository, passwordHasher, tokenGenerator);
    }
}
