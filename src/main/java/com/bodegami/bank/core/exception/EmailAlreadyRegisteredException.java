package com.bodegami.bank.core.exception;

public class EmailAlreadyRegisteredException extends RuntimeException {
    public EmailAlreadyRegisteredException(String message, Throwable e) {
        super(message, e);
    }
}
