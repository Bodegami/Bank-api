package com.bodegami.bank.domain.model;

public record Client(
        String name,
        String lastName,
        String email,
        String password
) {
}
