package com.bodegami.bank.core.domain;

public record PasswordHash(
        String value
) {
    @Override
    public String toString() {
        return "PasswordHash{}";
    }
}
