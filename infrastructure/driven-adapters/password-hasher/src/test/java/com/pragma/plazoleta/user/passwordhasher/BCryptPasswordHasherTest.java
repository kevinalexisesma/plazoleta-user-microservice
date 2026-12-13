package com.pragma.plazoleta.user.passwordhasher;

import com.pragma.plazoleta.user.model.exception.DomainValidationException;
import com.pragma.plazoleta.user.model.exception.ErrorMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BCryptPasswordHasherTest {

    private static final String RAW_PASSWORD = "secret123";
    private static final int MAX_PASSWORD_BYTES = 72;
    private static final BCryptPasswordEncoder BCRYPT_VERIFIER = new BCryptPasswordEncoder();

    private final BCryptPasswordHasher passwordHasher = new BCryptPasswordHasher();

    private static Stream<String> passwordsLongerThanMaxBytes() {
        return Stream.of(
                "a".repeat(MAX_PASSWORD_BYTES + 1),
                "ñ".repeat(MAX_PASSWORD_BYTES / 2 + 1)
        );
    }

    @Test
    void shouldReturnBCryptHashThatMatchesRawPassword() {
        String hash = passwordHasher.hash(RAW_PASSWORD);

        assertThat(hash)
                .isNotEqualTo(RAW_PASSWORD)
                .startsWith("$2a$10$")
                .hasSize(60);
        assertThat(BCRYPT_VERIFIER.matches(RAW_PASSWORD, hash)).isTrue();
    }

    @Test
    void shouldReturnDifferentHashEachTimeForSamePassword() {
        String firstHash = passwordHasher.hash(RAW_PASSWORD);
        String secondHash = passwordHasher.hash(RAW_PASSWORD);

        assertThat(firstHash).isNotEqualTo(secondHash);
    }

    @Test
    void shouldHashPasswordWithMaxAllowedBytes() {
        String longestPassword = "a".repeat(MAX_PASSWORD_BYTES);

        String hash = passwordHasher.hash(longestPassword);

        assertThat(BCRYPT_VERIFIER.matches(longestPassword, hash)).isTrue();
    }

    @ParameterizedTest
    @MethodSource("passwordsLongerThanMaxBytes")
    void shouldThrowWhenPasswordIsLongerThanMaxBytes(String password) {
        assertThatThrownBy(() -> passwordHasher.hash(password))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage(ErrorMessage.PASSWORD_TOO_LONG.format(MAX_PASSWORD_BYTES));
    }

    @Test
    void shouldMatchRawPasswordAgainstItsHash() {
        String hash = BCRYPT_VERIFIER.encode(RAW_PASSWORD);

        assertThat(passwordHasher.isMatch(RAW_PASSWORD, hash)).isTrue();
    }

    @Test
    void shouldNotMatchDifferentPassword() {
        String hash = BCRYPT_VERIFIER.encode(RAW_PASSWORD);

        assertThat(passwordHasher.isMatch("secret124", hash)).isFalse();
    }

    @Test
    void shouldNotMatchPasswordLongerThanMaxBytesEvenIfBCryptWouldAcceptIt() {
        String longestPassword = "a".repeat(MAX_PASSWORD_BYTES);
        String hash = BCRYPT_VERIFIER.encode(longestPassword);

        assertThat(BCRYPT_VERIFIER.matches(longestPassword + "b", hash)).isTrue();
        assertThat(passwordHasher.isMatch(longestPassword + "b", hash)).isFalse();
    }
}
