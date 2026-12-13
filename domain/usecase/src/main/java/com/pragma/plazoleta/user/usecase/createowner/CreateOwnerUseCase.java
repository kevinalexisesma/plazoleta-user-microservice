package com.pragma.plazoleta.user.usecase.createowner;

import com.pragma.plazoleta.user.model.role.Role;
import com.pragma.plazoleta.user.model.security.gateways.PasswordHasher;
import com.pragma.plazoleta.user.model.user.User;
import com.pragma.plazoleta.user.model.user.gateways.UserRepository;
import com.pragma.plazoleta.user.model.user.validator.UserUniquenessValidator;
import com.pragma.plazoleta.user.model.user.validator.UserValidator;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateOwnerUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public User createOwner(User owner) {
        UserValidator.validateCommonFields(owner);
        UserValidator.validateLegalAge(owner.getBirthDate());
        UserUniquenessValidator.validateIsNotRegistered(owner, userRepository);

        User ownerToSave = owner.toBuilder()
                .id(null)
                .role(Role.OWNER)
                .password(passwordHasher.hash(owner.getPassword()))
                .build();

        return userRepository.save(ownerToSave);
    }
}
