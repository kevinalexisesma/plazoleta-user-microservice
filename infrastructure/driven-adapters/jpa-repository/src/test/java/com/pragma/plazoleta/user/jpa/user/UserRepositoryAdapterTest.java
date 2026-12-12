package com.pragma.plazoleta.user.jpa.user;

import com.pragma.plazoleta.user.jpa.role.RoleData;
import com.pragma.plazoleta.user.jpa.role.RoleDataRepository;
import com.pragma.plazoleta.user.model.exception.AlreadyExistsException;
import com.pragma.plazoleta.user.model.exception.ErrorMessage;
import com.pragma.plazoleta.user.model.exception.MissingConfigurationException;
import com.pragma.plazoleta.user.model.role.Role;
import com.pragma.plazoleta.user.model.user.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserRepositoryAdapterTest {

    private static final String EMAIL = "ana.diaz@mail.com";
    private static final String IDENTITY_DOCUMENT = "1090123456";
    private static final Long USER_ID = 1L;
    private static final RoleData OWNER_ROLE_DATA = RoleData.builder()
            .id(2L)
            .name(Role.OWNER.name())
            .description("Propietario de restaurante")
            .build();

    @Mock
    private UserDataRepository userDataRepository;

    @Mock
    private RoleDataRepository roleDataRepository;

    @InjectMocks
    private UserRepositoryAdapter userRepositoryAdapter;

    @Captor
    private ArgumentCaptor<UserData> userDataCaptor;

    private static User newOwner() {
        return User.builder()
                .name("Ana")
                .lastName("Diaz")
                .identityDocument("1090123456")
                .cellPhone("+573005698325")
                .birthDate(LocalDate.of(1995, 4, 10))
                .email(EMAIL)
                .password("$2a$10$hashedSecret")
                .role(Role.OWNER)
                .build();
    }

    private static User savedOwner() {
        return newOwner().toBuilder()
                .id(USER_ID)
                .build();
    }

    private static UserData savedOwnerData() {
        return UserData.builder()
                .id(USER_ID)
                .name("Ana")
                .lastName("Diaz")
                .identityDocument("1090123456")
                .cellPhone("+573005698325")
                .birthDate(LocalDate.of(1995, 4, 10))
                .email(EMAIL)
                .password("$2a$10$hashedSecret")
                .role(OWNER_ROLE_DATA)
                .build();
    }

    private static DataIntegrityViolationException integrityViolation(String databaseMessage) {
        return new DataIntegrityViolationException("could not execute statement", new SQLException(databaseMessage));
    }

    private void givenOwnerRoleIsConfigured() {
        when(roleDataRepository.findByName(Role.OWNER.name())).thenReturn(Optional.of(OWNER_ROLE_DATA));
    }

    @Test
    void shouldSendMappedUserToRepositoryAndReturnSavedUser() {
        User owner = newOwner();
        givenOwnerRoleIsConfigured();
        when(userDataRepository.save(any(UserData.class))).thenReturn(savedOwnerData());

        User savedOwner = userRepositoryAdapter.save(owner);

        verify(userDataRepository).save(userDataCaptor.capture());
        UserData sentOwnerData = userDataCaptor.getValue();
        assertThat(sentOwnerData).usingRecursiveComparison().ignoringFields("role").isEqualTo(owner);
        assertThat(sentOwnerData.getRole()).isSameAs(OWNER_ROLE_DATA);
        assertThat(savedOwner).usingRecursiveComparison().isEqualTo(savedOwner());
    }

    @Test
    void shouldThrowAndNotSaveWhenRoleIsNotConfigured() {
        when(roleDataRepository.findByName(Role.OWNER.name())).thenReturn(Optional.empty());
        User owner = newOwner();

        assertThatThrownBy(() -> userRepositoryAdapter.save(owner))
                .isInstanceOf(MissingConfigurationException.class)
                .hasMessage("Role OWNER is not configured");

        verifyNoInteractions(userDataRepository);
    }

    @Test
    void shouldThrowAlreadyExistsWhenEmailUniqueConstraintIsViolated() {
        DataIntegrityViolationException violation = integrityViolation(
                "Duplicate entry 'ana.diaz@mail.com' for key 'usuarios.uk_usuarios_correo'");
        givenOwnerRoleIsConfigured();
        when(userDataRepository.save(any(UserData.class))).thenThrow(violation);
        User owner = newOwner();

        assertThatThrownBy(() -> userRepositoryAdapter.save(owner))
                .isInstanceOf(AlreadyExistsException.class)
                .hasMessage(ErrorMessage.EMAIL_ALREADY_EXISTS.format())
                .hasCause(violation);
    }

    @Test
    void shouldThrowAlreadyExistsWhenIdentityDocumentUniqueConstraintIsViolated() {
        DataIntegrityViolationException violation = integrityViolation(
                "Duplicate entry '1090123456' for key 'usuarios.uk_usuarios_numero_documento'");
        givenOwnerRoleIsConfigured();
        when(userDataRepository.save(any(UserData.class))).thenThrow(violation);
        User owner = newOwner();

        assertThatThrownBy(() -> userRepositoryAdapter.save(owner))
                .isInstanceOf(AlreadyExistsException.class)
                .hasMessage(ErrorMessage.IDENTITY_DOCUMENT_ALREADY_EXISTS.format())
                .hasCause(violation);
    }

    @Test
    void shouldRethrowWhenAnotherConstraintIsViolated() {
        DataIntegrityViolationException violation = integrityViolation(
                "Cannot add or update a child row: a foreign key constraint fails (fk_usuarios_roles)");
        givenOwnerRoleIsConfigured();
        when(userDataRepository.save(any(UserData.class))).thenThrow(violation);
        User owner = newOwner();

        assertThatThrownBy(() -> userRepositoryAdapter.save(owner))
                .isSameAs(violation);
    }

    @Test
    void shouldRethrowWhenViolationHasNoDetail() {
        DataIntegrityViolationException violation = integrityViolation(null);
        givenOwnerRoleIsConfigured();
        when(userDataRepository.save(any(UserData.class))).thenThrow(violation);
        User owner = newOwner();

        assertThatThrownBy(() -> userRepositoryAdapter.save(owner))
                .isSameAs(violation);
    }

    @Test
    void shouldReturnMappedUserWhenEmailExists() {
        when(userDataRepository.findByEmail(EMAIL)).thenReturn(Optional.of(savedOwnerData()));

        Optional<User> user = userRepositoryAdapter.findByEmail(EMAIL);

        assertThat(user).get().usingRecursiveComparison().isEqualTo(savedOwner());
    }

    @Test
    void shouldReturnEmptyWhenEmailDoesNotExist() {
        when(userDataRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        Optional<User> user = userRepositoryAdapter.findByEmail(EMAIL);

        assertThat(user).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldDelegateIdentityDocumentExistenceToRepository(boolean isRegistered) {
        when(userDataRepository.existsByIdentityDocument(IDENTITY_DOCUMENT)).thenReturn(isRegistered);

        assertThat(userRepositoryAdapter.existsByIdentityDocument(IDENTITY_DOCUMENT)).isEqualTo(isRegistered);
    }

    @Test
    void shouldReturnMappedUserWhenIdExists() {
        when(userDataRepository.findById(USER_ID)).thenReturn(Optional.of(savedOwnerData()));

        Optional<User> user = userRepositoryAdapter.findById(USER_ID);

        assertThat(user).get().usingRecursiveComparison().isEqualTo(savedOwner());
    }

    @Test
    void shouldReturnEmptyWhenIdDoesNotExist() {
        when(userDataRepository.findById(USER_ID)).thenReturn(Optional.empty());

        Optional<User> user = userRepositoryAdapter.findById(USER_ID);

        assertThat(user).isEmpty();
    }
}
