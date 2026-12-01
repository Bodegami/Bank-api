package com.bodegami.bank.core.domain;

import java.util.Locale;

public record Client(
        Long id,
        String name,
        String lastName,
        String email,
        PasswordHash passwordHash
) {
    public static Client register(String name, String lastName, String email, String passwordHash) {
        return new Client(null, name, lastName, email.toLowerCase(Locale.ROOT), new PasswordHash(passwordHash));
    }

    @Override
    public String toString() {
        return "Client{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}
