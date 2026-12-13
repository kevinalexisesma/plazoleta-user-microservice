package com.pragma.plazoleta.user.usecase.createemployee;

import com.pragma.plazoleta.user.model.exception.DomainValidationException;
import com.pragma.plazoleta.user.model.exception.ErrorMessage;
import com.pragma.plazoleta.user.model.exception.ForbiddenOperationException;
import com.pragma.plazoleta.user.model.restaurant.Restaurant;
import com.pragma.plazoleta.user.model.restaurant.gateways.RestaurantGateway;
import com.pragma.plazoleta.user.model.role.Role;
import com.pragma.plazoleta.user.model.security.gateways.PasswordHasher;
import com.pragma.plazoleta.user.model.user.User;
import com.pragma.plazoleta.user.model.user.gateways.UserRepository;
import com.pragma.plazoleta.user.model.user.validator.UserUniquenessValidator;
import com.pragma.plazoleta.user.model.user.validator.UserValidator;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateEmployeeUseCase {

    private final UserRepository userRepository;
    private final RestaurantGateway restaurantGateway;
    private final PasswordHasher passwordHasher;

    public User createEmployee(User employee, Long ownerId) {
        UserValidator.validateCommonFields(employee);
        UserValidator.validateRestaurantId(employee.getRestaurantId());
        validateRestaurantOwnership(employee.getRestaurantId(), ownerId);
        UserUniquenessValidator.validateIsNotRegistered(employee, userRepository);

        User employeeToSave = employee.toBuilder()
                .id(null)
                .role(Role.EMPLOYEE)
                .password(passwordHasher.hash(employee.getPassword()))
                .build();

        return userRepository.save(employeeToSave);
    }

    private void validateRestaurantOwnership(Long restaurantId, Long ownerId) {
        Restaurant restaurant = restaurantGateway.findById(restaurantId)
                .orElseThrow(() -> new DomainValidationException(
                        ErrorMessage.RESTAURANT_NOT_FOUND.format(restaurantId)));

        if (!ownerId.equals(restaurant.ownerId())) {
            throw new ForbiddenOperationException(
                    ErrorMessage.USER_IS_NOT_RESTAURANT_OWNER.format(ownerId, restaurantId));
        }
    }
}
