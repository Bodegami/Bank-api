package com.bodegami.bank.core.exception;

import org.springframework.dao.DataIntegrityViolationException;

public class EmailAlreadyRegisteredException extends RuntimeException {
    public EmailAlreadyRegisteredException(DataIntegrityViolationException e) {
    }

    public EmailAlreadyRegisteredException(String message, Throwable e) {
        super(message, e);
    }
}
