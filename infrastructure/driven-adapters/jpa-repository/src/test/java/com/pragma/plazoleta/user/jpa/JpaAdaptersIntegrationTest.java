package com.pragma.plazoleta.user.jpa;

import com.pragma.plazoleta.user.jpa.role.RoleRepositoryAdapter;
import com.pragma.plazoleta.user.jpa.user.UserRepositoryAdapter;
import com.pragma.plazoleta.user.model.exception.AlreadyExistsException;
import com.pragma.plazoleta.user.model.exception.ErrorMessage;
import com.pragma.plazoleta.user.model.role.Role;
import com.pragma.plazoleta.user.model.user.User;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=validate")
@Import({UserRepositoryAdapter.class, RoleRepositoryAdapter.class})
@Testcontainers(disabledWithoutDocker = true)
class JpaAdaptersIntegrationTest {

    private static final String OWNER_ROLE_NAME = "OWNER";

    @Container
    @ServiceConnection
    static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4");

    @Autowired
    private UserRepositoryAdapter userRepositoryAdapter;

    @Autowired
    private RoleRepositoryAdapter roleRepositoryAdapter;

    @Autowired
    private EntityManager entityManager;

    private User newOwner(String email, String identityDocument) {
        Role ownerRole = roleRepositoryAdapter.findByName(OWNER_ROLE_NAME).orElseThrow();
        return User.builder()
                .name("Ana")
                .lastName("Diaz")
                .identityDocument(identityDocument)
                .cellPhone("+573005698325")
                .birthDate(LocalDate.of(1995, 4, 10))
                .email(email)
                .password("$2a$10$hashedSecret")
                .role(ownerRole)
                .build();
    }

    @ParameterizedTest
    @ValueSource(strings = {"ADMIN", "OWNER", "EMPLOYEE", "CLIENT"})
    void shouldFindRoleSeededByMigrations(String roleName) {
        assertThat(roleRepositoryAdapter.findByName(roleName))
                .get()
                .extracting(Role::getName)
                .isEqualTo(roleName);
    }

    @Test
    void shouldSaveUserAndReadItBackFromDatabase() {
        User owner = newOwner("ana.diaz@mail.com", "1090123456");

        User savedOwner = userRepositoryAdapter.save(owner);
        entityManager.flush();
        entityManager.clear();

        assertThat(savedOwner.getId()).isNotNull();
        assertThat(userRepositoryAdapter.findByEmail("ana.diaz@mail.com"))
                .get()
                .usingRecursiveComparison()
                .isEqualTo(savedOwner);
    }

    @Test
    void shouldFindSavedUserByIdWithItsRole() {
        User savedOwner = userRepositoryAdapter.save(newOwner("find.by.id@mail.com", "1090123457"));
        entityManager.flush();
        entityManager.clear();

        Optional<User> foundOwner = userRepositoryAdapter.findById(savedOwner.getId());

        assertThat(foundOwner)
                .get()
                .usingRecursiveComparison()
                .isEqualTo(savedOwner);
        assertThat(foundOwner)
                .get()
                .extracting(user -> user.getRole().getName())
                .isEqualTo(OWNER_ROLE_NAME);
    }

    @Test
    void shouldReturnEmptyWhenIdIsNotSaved() {
        assertThat(userRepositoryAdapter.findById(Long.MAX_VALUE)).isEmpty();
    }

    @Test
    void shouldThrowAlreadyExistsWhenEmailIsAlreadySaved() {
        userRepositoryAdapter.save(newOwner("repeated@mail.com", "1090123458"));
        User ownerWithSameEmail = newOwner("repeated@mail.com", "1090123459");

        assertThatThrownBy(() -> userRepositoryAdapter.save(ownerWithSameEmail))
                .isInstanceOf(AlreadyExistsException.class)
                .hasMessage(ErrorMessage.EMAIL_ALREADY_EXISTS.format())
                .hasCauseInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldThrowAlreadyExistsWhenIdentityDocumentIsAlreadySaved() {
        userRepositoryAdapter.save(newOwner("first.owner@mail.com", "1090123460"));
        User ownerWithSameIdentityDocument = newOwner("second.owner@mail.com", "1090123460");

        assertThatThrownBy(() -> userRepositoryAdapter.save(ownerWithSameIdentityDocument))
                .isInstanceOf(AlreadyExistsException.class)
                .hasMessage(ErrorMessage.IDENTITY_DOCUMENT_ALREADY_EXISTS.format())
                .hasCauseInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldTellWhetherIdentityDocumentIsAlreadySaved() {
        userRepositoryAdapter.save(newOwner("document.owner@mail.com", "1090123461"));
        entityManager.flush();

        assertThat(userRepositoryAdapter.existsByIdentityDocument("1090123461")).isTrue();
        assertThat(userRepositoryAdapter.existsByIdentityDocument("1090123462")).isFalse();
    }
}
