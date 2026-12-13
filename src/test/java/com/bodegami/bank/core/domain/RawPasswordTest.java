package com.bodegami.bank.core.domain;

import com.bodegami.bank.application.port.input.RawPassword;
import com.bodegami.bank.core.exception.InvalidPasswordException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RawPasswordTest {

    @Test
    void givenPasswordOver72Bytes_whenCreate_thenThrowsInvalidPasswordException() {
        var value = "あ".repeat(25);

        assertThrows(InvalidPasswordException.class, () -> new RawPassword(value));
    }

    @Test
    void givenPasswordWithExactly72Bytes_whenCreate_thenDoesNotThrow() {
        var value = "あ".repeat(24);

        assertDoesNotThrow(() -> new RawPassword(value));
    }

    @Test
    void givenNullPassword_whenCreate_thenThrowsInvalidPasswordException() {
        assertThrows(InvalidPasswordException.class, () -> new RawPassword(null));
    }
}
