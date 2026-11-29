package com.bodegami.bank.core.service;

import com.bodegami.bank.application.port.output.PasswordHasherPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class EncoderService implements PasswordHasherPort {

    private final PasswordEncoder passwordEncoder;

    public EncoderService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public String encode(String password) {
        var encoded = passwordEncoder.encode(password);

        System.out.printf("--------- PASS: %s", encoded);
        return encoded;
    }
}
