package com.pragma.plazoleta.user.model.exception;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class DomainExceptionTest {

    private static final String MESSAGE = ErrorMessage.USER_NOT_FOUND.format(7L);
    private static final IllegalStateException CAUSE = new IllegalStateException("Database is down");

    private static Stream<Named<Function<String, DomainException>>> exceptionsWithMessage() {
        return Stream.of(
                Named.of("DomainValidationException", DomainValidationException::new),
                Named.of("AlreadyExistsException", AlreadyExistsException::new),
                Named.of("NotFoundException", NotFoundException::new),
                Named.of("MissingConfigurationException", MissingConfigurationException::new),
                Named.of("InvalidCredentialsException", InvalidCredentialsException::new),
                Named.of("ForbiddenOperationException", ForbiddenOperationException::new)
        );
    }

    private static Stream<Named<BiFunction<String, Throwable, DomainException>>> exceptionsWithMessageAndCause() {
        return Stream.of(
                Named.of("DomainValidationException", DomainValidationException::new),
                Named.of("AlreadyExistsException", AlreadyExistsException::new),
                Named.of("NotFoundException", NotFoundException::new),
                Named.of("MissingConfigurationException", MissingConfigurationException::new),
                Named.of("InvalidCredentialsException", InvalidCredentialsException::new),
                Named.of("ExternalServiceException", ExternalServiceException::new)
        );
    }

    @ParameterizedTest
    @MethodSource("exceptionsWithMessage")
    void shouldKeepMessage(Function<String, DomainException> exceptionFactory) {
        DomainException exception = exceptionFactory.apply(MESSAGE);

        assertThat(exception)
                .hasMessage(MESSAGE)
                .hasNoCause();
    }

    @ParameterizedTest
    @MethodSource("exceptionsWithMessageAndCause")
    void shouldKeepMessageAndOriginalCause(BiFunction<String, Throwable, DomainException> exceptionFactory) {
        DomainException exception = exceptionFactory.apply(MESSAGE, CAUSE);

        assertThat(exception)
                .hasMessage(MESSAGE)
                .hasCause(CAUSE);
    }
}
