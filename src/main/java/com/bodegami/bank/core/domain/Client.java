package com.bodegami.bank.core.domain;

import java.util.Locale;

public record Client(
        Long id,
        String name,
        String lastName,
        String email,
        Password password
) {

    public Client(String name, String lastName, String email, String passwordHash) {
        this(null, name, lastName, email.toLowerCase(Locale.ROOT), new Password(passwordHash));
    }

    public static Client register(String name, String lastName, String email, String passwordHash) {
        return new Client(null, name, lastName, email.toLowerCase(Locale.ROOT), new Password(passwordHash));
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
