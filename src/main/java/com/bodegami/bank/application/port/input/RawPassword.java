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
        if (value.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new InvalidPasswordException("Invalid password! Please, try again with another password.");
        }
    }

    @Override
    public String toString() {
        return "RawPassword{}";
    }
}
