package com.bodegami.bank.application.port.input;

import com.bodegami.bank.core.exception.InvalidPasswordException;

import java.nio.charset.StandardCharsets;

public record RawPassword(
        String value
) {

    public RawPassword {
        validatePassUTF(value);
    }

    private static void validatePassUTF(String value) {
        if (value == null) {
            throw new InvalidPasswordException("Password must not be null!");
        }

        if (value.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new InvalidPasswordException("Password invalid, try another password!");
        }
    }

    @Override
    public String toString() {
        return "RawPassword{}";
    }
}
