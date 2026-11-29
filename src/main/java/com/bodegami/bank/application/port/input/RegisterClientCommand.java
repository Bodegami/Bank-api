package com.bodegami.bank.application.port.input;

public record RegisterClientCommand(
        String name,
        String lastName,
        String email,
        String password
) {
    @Override
    public String toString() {
        return "RegisterClientCommand{" +
                "name='" + name + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}
