package com.bodegami.bank.application.port.input;

import com.bodegami.bank.core.domain.Email;
import com.bodegami.bank.core.domain.RawPassword;

public record RegisterClientCommand(
        String name,
        String lastName,
        Email email,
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
