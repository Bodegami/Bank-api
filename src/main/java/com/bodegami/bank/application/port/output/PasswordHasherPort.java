package com.bodegami.bank.application.port.output;

public interface PasswordHasherPort {
    String encode(String password);
}
