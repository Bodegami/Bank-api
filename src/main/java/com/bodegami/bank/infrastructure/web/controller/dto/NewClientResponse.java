package com.bodegami.bank.infrastructure.web.controller.dto;

public record NewClientResponse(
        Long id,
        String name,
        String lastName,
        String email
) {
}
