package com.pragma.plazoleta.user.usecase.login;

import com.pragma.plazoleta.user.model.exception.ErrorMessage;
import com.pragma.plazoleta.user.model.exception.InvalidCredentialsException;
import com.pragma.plazoleta.user.model.security.gateways.PasswordHasher;
import com.pragma.plazoleta.user.model.security.gateways.TokenGenerator;
import com.pragma.plazoleta.user.model.user.User;
import com.pragma.plazoleta.user.model.user.gateways.UserRepository;
import com.pragma.plazoleta.user.model.user.validator.UserValidator;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class LoginUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final TokenGenerator tokenGenerator;

    public String login(String email, String password) {
        UserValidator.validateCredentials(email, password);

        User user = userRepository.findByEmail(email)
                .filter(foundUser -> passwordHasher.isMatch(password, foundUser.getPassword()))
                .orElseThrow(() -> new InvalidCredentialsException(ErrorMessage.INVALID_CREDENTIALS.format()));

        return tokenGenerator.generate(user);
    }
}
