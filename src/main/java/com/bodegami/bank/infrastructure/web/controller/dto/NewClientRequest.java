package com.bodegami.bank.infrastructure.web.controller.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NewClientRequest(
        @NotBlank @Size(max = 30) String name,
        @NotBlank @Size(max = 50) String lastName,
        @NotBlank @Email @Size(min = 10, max = 40) String email,
        @NotBlank @Size(min = 8, max = 30) String password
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
