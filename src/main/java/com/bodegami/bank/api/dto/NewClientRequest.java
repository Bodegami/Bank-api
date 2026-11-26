package com.bodegami.bank.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record NewClientRequest(
        @NotBlank String name,
        @NotBlank String lastName,
        @Email String email,
        @NotBlank String password
) {
}
