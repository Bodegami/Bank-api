package com.bodegami.bank.core.domain;


public record Client(
        Long id,
        String name,
        String lastName,
        Email email,
        PasswordHash passwordHash
) {
    public static Client register(String name, String lastName, Email rawEmail, PasswordHash password) {
        return new Client(null, name, lastName, rawEmail, password);
    }

    @Override
    public String toString() {
        return "Client{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email.value() + '\'' +
                '}';
    }
}
