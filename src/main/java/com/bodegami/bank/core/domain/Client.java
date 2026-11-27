package com.bodegami.bank.core.domain;

public record Client(
        String name,
        String lastName,
        String email,
        String password
) {
}
