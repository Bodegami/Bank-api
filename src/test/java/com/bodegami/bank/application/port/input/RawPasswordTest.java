package com.bodegami.bank.application.port.input;

import com.bodegami.bank.core.exception.InvalidPasswordException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class RawPasswordTest {

    @Test
    void givenPasswordOver72Bytes_whenCreate_thenThrowsInvalidPasswordException() {
        var value = "あ".repeat(25);

        assertThrows(InvalidPasswordException.class, () -> new RawPassword(value));
    }
}
