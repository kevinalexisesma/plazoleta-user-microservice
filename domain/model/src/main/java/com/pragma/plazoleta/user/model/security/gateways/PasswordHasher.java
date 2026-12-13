package com.pragma.plazoleta.user.model.security.gateways;

public interface PasswordHasher {

    String hash(String rawPassword);

    boolean isMatch(String rawPassword, String hashedPassword);
}
