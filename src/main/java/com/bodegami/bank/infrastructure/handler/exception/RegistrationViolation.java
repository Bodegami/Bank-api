package com.bodegami.bank.infrastructure.handler.exception;

import org.springframework.dao.DataIntegrityViolationException;

public class RegistrationViolation extends RuntimeException {
    public RegistrationViolation(DataIntegrityViolationException e) {
    }

    public RegistrationViolation(String message) {
        super(message);
    }
}
