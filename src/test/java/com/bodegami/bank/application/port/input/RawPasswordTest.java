package com.bodegami.bank.application.port.input;

import com.bodegami.bank.core.domain.RawPassword;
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
    void givenPasswordOver70Bytes_whenCreate_DoesNotThrowsInvalidPasswordException() {
        var value = "あ".repeat(24);

        assertDoesNotThrow(() -> new RawPassword(value));
    }

    @Test
    void givenNullPassword_whenCreate_thenThrowsInvalidPasswordException() {
        assertThrows(InvalidPasswordException.class, () -> new RawPassword(null));
    }
}
