package com.pragma.plazoleta.user.usecase.createowner;

import com.pragma.plazoleta.user.model.exception.AlreadyExistsException;
import com.pragma.plazoleta.user.model.exception.DomainValidationException;
import com.pragma.plazoleta.user.model.role.Role;
import com.pragma.plazoleta.user.model.security.gateways.PasswordHasher;
import com.pragma.plazoleta.user.model.user.User;
import com.pragma.plazoleta.user.model.user.gateways.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateOwnerUseCaseTest {

    private static final String EMAIL = "ana.diaz@mail.com";
    private static final String IDENTITY_DOCUMENT = "1090123456";
    private static final String RAW_PASSWORD = "secret123";
    private static final String HASHED_PASSWORD = "$2a$10$hashedSecret";

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordHasher passwordHasher;

    @InjectMocks
    private CreateOwnerUseCase createOwnerUseCase;

    @Captor
    private ArgumentCaptor<User> userCaptor;

    private static User validOwner() {
        return User.builder()
                .name("Ana")
                .lastName("Diaz")
                .identityDocument(IDENTITY_DOCUMENT)
                .cellPhone("+573005698325")
                .birthDate(LocalDate.now().minusYears(30))
                .email(EMAIL)
                .password(RAW_PASSWORD)
                .build();
    }

    private void givenEmailIsNotRegistered() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
    }

    private void givenIdentityDocumentIsNotRegistered() {
        when(userRepository.existsByIdentityDocument(IDENTITY_DOCUMENT)).thenReturn(false);
    }

    private void givenPasswordIsHashed() {
        when(passwordHasher.hash(RAW_PASSWORD)).thenReturn(HASHED_PASSWORD);
    }

    @Test
    void shouldReturnOwnerSavedByRepository() {
        User savedOwner = validOwner().toBuilder()
                .id(1L)
                .build();
        givenEmailIsNotRegistered();
        givenIdentityDocumentIsNotRegistered();
        givenPasswordIsHashed();
        when(userRepository.save(any(User.class))).thenReturn(savedOwner);

        User result = createOwnerUseCase.createOwner(validOwner());

        assertThat(result).isSameAs(savedOwner);
    }

    @Test
    void shouldSaveOwnerWithHashedPasswordAndOwnerRole() {
        givenEmailIsNotRegistered();
        givenIdentityDocumentIsNotRegistered();
        givenPasswordIsHashed();

        createOwnerUseCase.createOwner(validOwner());

        verify(userRepository).save(userCaptor.capture());
        User ownerToSave = userCaptor.getValue();
        assertThat(ownerToSave.getPassword()).isEqualTo(HASHED_PASSWORD);
        assertThat(ownerToSave.getRole()).isEqualTo(Role.OWNER);
    }

    @Test
    void shouldIgnoreIdAndRoleSentInTheRequest() {
        User request = validOwner().toBuilder()
                .id(99L)
                .role(Role.ADMIN)
                .build();
        givenEmailIsNotRegistered();
        givenIdentityDocumentIsNotRegistered();
        givenPasswordIsHashed();

        createOwnerUseCase.createOwner(request);

        verify(userRepository).save(userCaptor.capture());
        User ownerToSave = userCaptor.getValue();
        assertThat(ownerToSave.getId()).isNull();
        assertThat(ownerToSave.getRole()).isEqualTo(Role.OWNER);
    }

    @Test
    void shouldThrowAndTouchNoDependencyWhenCommonFieldsAreInvalid() {
        User request = validOwner().toBuilder()
                .email("ana.diaz_mail.com")
                .build();

        assertThatThrownBy(() -> createOwnerUseCase.createOwner(request))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("Incorrect email structure");

        verifyNoInteractions(userRepository, passwordHasher);
    }

    @Test
    void shouldThrowAndTouchNoDependencyWhenOwnerIsUnderage() {
        User request = validOwner().toBuilder()
                .birthDate(LocalDate.now().minusYears(17))
                .build();

        assertThatThrownBy(() -> createOwnerUseCase.createOwner(request))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("The user must be at least 18 years old");

        verifyNoInteractions(userRepository, passwordHasher);
    }

    @Test
    void shouldThrowAndNotSaveWhenEmailIsAlreadyRegistered() {
        User registeredUser = validOwner().toBuilder()
                .id(5L)
                .build();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(registeredUser));

        assertThatThrownBy(() -> createOwnerUseCase.createOwner(validOwner()))
                .isInstanceOf(AlreadyExistsException.class)
                .hasMessage("This email is already registered");

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordHasher);
    }

    @Test
    void shouldThrowAndNotSaveWhenIdentityDocumentIsAlreadyRegistered() {
        givenEmailIsNotRegistered();
        when(userRepository.existsByIdentityDocument(IDENTITY_DOCUMENT)).thenReturn(true);

        assertThatThrownBy(() -> createOwnerUseCase.createOwner(validOwner()))
                .isInstanceOf(AlreadyExistsException.class)
                .hasMessage("This identity document is already registered");

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordHasher);
    }
}
