package com.bodegami.bank.infrastructure.web.controller.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NewClientRequest(
        @NotBlank @Size(min = 2, max = 30) String name,
        @NotBlank @Size(min = 2, max = 50) String lastName,
        @NotBlank @Email @Size(min = 7, max = 100) String email,
        @NotBlank @Size(min = 8, max = 64) String password
) {
    @Override
    public String toString() {
        return "NewClientRequest{" +
                "name='" + name + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}
