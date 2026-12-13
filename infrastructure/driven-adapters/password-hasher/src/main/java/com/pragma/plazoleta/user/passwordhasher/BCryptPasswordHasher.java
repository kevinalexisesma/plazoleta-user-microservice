package com.pragma.plazoleta.user.passwordhasher;

import com.pragma.plazoleta.user.model.exception.DomainValidationException;
import com.pragma.plazoleta.user.model.exception.ErrorMessage;
import com.pragma.plazoleta.user.model.security.gateways.PasswordHasher;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class BCryptPasswordHasher implements PasswordHasher {

    private static final int STRENGTH = 10;
    private static final int MAX_PASSWORD_BYTES = 72;

    private final BCryptPasswordEncoder bcryptEncoder = new BCryptPasswordEncoder(STRENGTH);

    @Override
    public String hash(String rawPassword) {
        if (isTooLong(rawPassword)) {
            throw new DomainValidationException(ErrorMessage.PASSWORD_TOO_LONG.format(MAX_PASSWORD_BYTES));
        }
        return bcryptEncoder.encode(rawPassword);
    }

    @Override
    public boolean isMatch(String rawPassword, String hashedPassword) {
        return !isTooLong(rawPassword) && bcryptEncoder.matches(rawPassword, hashedPassword);
    }

    private static boolean isTooLong(String rawPassword) {
        return rawPassword.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES;
    }
}
