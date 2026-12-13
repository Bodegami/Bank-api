package com.bodegami.bank.core.domain;

import com.bodegami.bank.application.port.input.RawEmail;
import com.bodegami.bank.core.exception.InvalidEmailException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Locale;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RawEmailTest {

    @ParameterizedTest
    @MethodSource("provideEmailsToNormalize")
    void givenAEmail_whenCreate_shouldNormalizeBeforeCreate(String email) {
        var expectedEmail = email.trim().toLowerCase(Locale.ROOT);
        var result = assertDoesNotThrow(() -> new RawEmail(email));

        assertNotNull(result);
        assertInstanceOf(RawEmail.class, result);
        assertEquals(expectedEmail, result.value());
    }

    private static Stream<Arguments> provideEmailsToNormalize() {
        return Stream.of(
                Arguments.of("Dev@Email.COM"),
                Arguments.of(" dev@email.com "),
                Arguments.of("dev@gmial.com")
        );
    }

    @ParameterizedTest
    @MethodSource("provideInvalidEmails")
    void givenInvalidEmailFormated_whenCreate_shouldThrowException(String email, String error) {
        var resultError = assertThrows(InvalidEmailException.class, () -> new RawEmail(email));
        assertEquals(error, resultError.getLocalizedMessage());
    }

    private static Stream<Arguments> provideInvalidEmails() {
        return Stream.of(
                Arguments.of("DevEmail.COM", "Invalid Email format! Please, send a valid email format!"),
                Arguments.of("Dev@@Email.COM", "Invalid Email format! Please, send a valid email format!"),
                Arguments.of(null, "Email cannot be null!")
        );
    }
}