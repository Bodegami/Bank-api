package com.bodegami.bank.application.port.input;

import com.bodegami.bank.core.exception.InvalidEmailException;

import java.util.Locale;
import java.util.regex.Pattern;

public record RawEmail(String value) {

    private static final Pattern FORMAT = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final String EMAIL_NULL = "Email cannot be null!";
    private static final String INVALID_EMAIL_FORMAT = "Invalid Email format! Please, send a valid email format!";

    public RawEmail {
        if (value == null) throw new InvalidEmailException(EMAIL_NULL);
        value = value.trim().toLowerCase(Locale.ROOT);
        if (!FORMAT.matcher(value).matches()) {
            throw new InvalidEmailException(INVALID_EMAIL_FORMAT);
        }
    }
}
