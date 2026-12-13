package com.pragma.plazoleta.user.model.user.validator;

import com.pragma.plazoleta.user.model.exception.AlreadyExistsException;
import com.pragma.plazoleta.user.model.exception.ErrorMessage;
import com.pragma.plazoleta.user.model.user.User;
import com.pragma.plazoleta.user.model.user.gateways.UserRepository;

public final class UserUniquenessValidator {

    private UserUniquenessValidator() {}

    public static void validateIsNotRegistered(User user, UserRepository userRepository) {
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new AlreadyExistsException(ErrorMessage.EMAIL_ALREADY_EXISTS.format());
        }
        if (userRepository.existsByIdentityDocument(user.getIdentityDocument())) {
            throw new AlreadyExistsException(ErrorMessage.IDENTITY_DOCUMENT_ALREADY_EXISTS.format());
        }
    }
}
