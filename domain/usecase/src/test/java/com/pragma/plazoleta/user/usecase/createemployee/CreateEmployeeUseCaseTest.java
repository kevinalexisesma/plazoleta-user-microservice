package com.pragma.plazoleta.user.usecase.createemployee;

import com.pragma.plazoleta.user.model.exception.AlreadyExistsException;
import com.pragma.plazoleta.user.model.exception.DomainValidationException;
import com.pragma.plazoleta.user.model.exception.ForbiddenOperationException;
import com.pragma.plazoleta.user.model.restaurant.Restaurant;
import com.pragma.plazoleta.user.model.restaurant.gateways.RestaurantGateway;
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

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateEmployeeUseCaseTest {

    private static final Long OWNER_ID = 2L;
    private static final Long RESTAURANT_ID = 1L;
    private static final String EMAIL = "luis.rojas@mail.com";
    private static final String IDENTITY_DOCUMENT = "1090654321";
    private static final String RAW_PASSWORD = "secret123";
    private static final String HASHED_PASSWORD = "$2a$10$hashedSecret";

    @Mock
    private UserRepository userRepository;

    @Mock
    private RestaurantGateway restaurantGateway;

    @Mock
    private PasswordHasher passwordHasher;

    @InjectMocks
    private CreateEmployeeUseCase createEmployeeUseCase;

    @Captor
    private ArgumentCaptor<User> userCaptor;

    private static User validEmployee() {
        return User.builder()
                .name("Luis")
                .lastName("Rojas")
                .identityDocument(IDENTITY_DOCUMENT)
                .cellPhone("+573005698326")
                .email(EMAIL)
                .password(RAW_PASSWORD)
                .restaurantId(RESTAURANT_ID)
                .build();
    }

    private void givenRestaurantIsOwnedBy(Long ownerId) {
        when(restaurantGateway.findById(RESTAURANT_ID))
                .thenReturn(Optional.of(new Restaurant(RESTAURANT_ID, ownerId)));
    }

    private void givenEmployeeCanBeCreated() {
        givenRestaurantIsOwnedBy(OWNER_ID);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(userRepository.existsByIdentityDocument(IDENTITY_DOCUMENT)).thenReturn(false);
        when(passwordHasher.hash(RAW_PASSWORD)).thenReturn(HASHED_PASSWORD);
    }

    @Test
    void shouldReturnEmployeeSavedByRepository() {
        User savedEmployee = validEmployee().toBuilder()
                .id(7L)
                .build();
        givenEmployeeCanBeCreated();
        when(userRepository.save(any(User.class))).thenReturn(savedEmployee);

        User result = createEmployeeUseCase.createEmployee(validEmployee(), OWNER_ID);

        assertThat(result).isSameAs(savedEmployee);
    }

    @Test
    void shouldSaveEmployeeOfTheRestaurantWithHashedPasswordIgnoringIdAndRoleSent() {
        User request = validEmployee().toBuilder()
                .id(99L)
                .role(Role.ADMIN)
                .build();
        givenEmployeeCanBeCreated();

        createEmployeeUseCase.createEmployee(request, OWNER_ID);

        verify(userRepository).save(userCaptor.capture());
        assertThat(userCaptor.getValue())
                .usingRecursiveComparison()
                .isEqualTo(validEmployee().toBuilder()
                        .role(Role.EMPLOYEE)
                        .password(HASHED_PASSWORD)
                        .build());
    }

    @Test
    void shouldThrowAndTouchNoDependencyWhenCommonFieldsAreInvalid() {
        User request = validEmployee().toBuilder()
                .email("luis.rojas_mail.com")
                .build();

        assertThatThrownBy(() -> createEmployeeUseCase.createEmployee(request, OWNER_ID))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("Incorrect email structure");

        verifyNoInteractions(restaurantGateway, userRepository, passwordHasher);
    }

    @Test
    void shouldThrowAndTouchNoDependencyWhenRestaurantIdIsMissing() {
        User request = validEmployee().toBuilder()
                .restaurantId(null)
                .build();

        assertThatThrownBy(() -> createEmployeeUseCase.createEmployee(request, OWNER_ID))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("restaurantId is required");

        verifyNoInteractions(restaurantGateway, userRepository, passwordHasher);
    }

    @Test
    void shouldThrowAndNotSaveWhenRestaurantDoesNotExist() {
        User request = validEmployee();
        when(restaurantGateway.findById(RESTAURANT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> createEmployeeUseCase.createEmployee(request, OWNER_ID))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("Restaurant 1 does not exist");

        verifyNoInteractions(userRepository, passwordHasher);
    }

    @Test
    void shouldThrowForbiddenAndNotSaveWhenRestaurantBelongsToAnotherOwner() {
        User request = validEmployee();
        givenRestaurantIsOwnedBy(5L);

        assertThatThrownBy(() -> createEmployeeUseCase.createEmployee(request, OWNER_ID))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessage("User 2 is not the owner of restaurant 1");

        verifyNoInteractions(userRepository, passwordHasher);
    }

    @Test
    void shouldThrowAndNotSaveWhenEmployeeIsAlreadyRegistered() {
        User request = validEmployee();
        givenRestaurantIsOwnedBy(OWNER_ID);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(validEmployee()));

        assertThatThrownBy(() -> createEmployeeUseCase.createEmployee(request, OWNER_ID))
                .isInstanceOf(AlreadyExistsException.class)
                .hasMessage("This email is already registered");

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordHasher);
    }
}
