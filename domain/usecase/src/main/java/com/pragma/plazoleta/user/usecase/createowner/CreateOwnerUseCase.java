package com.pragma.plazoleta.user.usecase.createowner;

import com.pragma.plazoleta.user.model.exception.AlreadyExistsException;
import com.pragma.plazoleta.user.model.exception.ErrorMessage;
import com.pragma.plazoleta.user.model.role.Role;
import com.pragma.plazoleta.user.model.security.gateways.PasswordHasher;
import com.pragma.plazoleta.user.model.user.User;
import com.pragma.plazoleta.user.model.user.gateways.UserRepository;
import com.pragma.plazoleta.user.model.user.validator.UserValidator;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateOwnerUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public User createOwner(User owner) {
        UserValidator.validateCommonFields(owner);
        UserValidator.validateLegalAge(owner.getBirthDate());
        validateEmailIsNotRegistered(owner.getEmail());
        validateIdentityDocumentIsNotRegistered(owner.getIdentityDocument());

        User ownerToSave = owner.toBuilder()
                .id(null)
                .role(Role.OWNER)
                .password(passwordHasher.hash(owner.getPassword()))
                .build();

        return userRepository.save(ownerToSave);
    }

    private void validateEmailIsNotRegistered(String email) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new AlreadyExistsException(ErrorMessage.EMAIL_ALREADY_EXISTS.format());
        }
    }

    private void validateIdentityDocumentIsNotRegistered(String identityDocument) {
        if (userRepository.existsByIdentityDocument(identityDocument)) {
            throw new AlreadyExistsException(ErrorMessage.IDENTITY_DOCUMENT_ALREADY_EXISTS.format());
        }
    }
}
