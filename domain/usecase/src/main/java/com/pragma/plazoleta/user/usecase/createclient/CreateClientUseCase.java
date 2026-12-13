package com.pragma.plazoleta.user.usecase.createclient;

import com.pragma.plazoleta.user.model.role.Role;
import com.pragma.plazoleta.user.model.security.gateways.PasswordHasher;
import com.pragma.plazoleta.user.model.user.User;
import com.pragma.plazoleta.user.model.user.gateways.UserRepository;
import com.pragma.plazoleta.user.model.user.validator.UserUniquenessValidator;
import com.pragma.plazoleta.user.model.user.validator.UserValidator;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateClientUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public User createClient(User client) {
        UserValidator.validateCommonFields(client);
        UserUniquenessValidator.validateIsNotRegistered(client, userRepository);

        User clientToSave = client.toBuilder()
                .id(null)
                .role(Role.CLIENT)
                .password(passwordHasher.hash(client.getPassword()))
                .build();

        return userRepository.save(clientToSave);
    }
}
