package com.bodegami.bank.core.domain;

public record Client(
        Long id,
        String name,
        String lastName,
        String email,
        String password
) {
    public Client(String name, String lastName, String email, String password) {
        this(null, name, lastName, email, password);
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
