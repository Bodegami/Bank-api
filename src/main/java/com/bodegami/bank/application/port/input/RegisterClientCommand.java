package com.bodegami.bank.application.port.input;

public record RegisterClientCommand(
        String name,
        String lastName,
        RawEmail email,
        RawPassword password
) {
    @Override
    public String toString() {
        return "RegisterClientCommand{" +
                "name='" + name + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email.value() + '\'' +
                '}';
    }
}
