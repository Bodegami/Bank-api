package com.bodegami.bank.infrastructure.security;

import com.bodegami.bank.application.port.input.RawPassword;
import com.bodegami.bank.application.port.output.PasswordHasherPort;
import com.bodegami.bank.core.domain.PasswordHash;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class BCryptPasswordHasher implements PasswordHasherPort {

    private final PasswordEncoder passwordEncoder;

    public BCryptPasswordHasher(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public PasswordHash encode(RawPassword password) {
        var passwordEncoded =  passwordEncoder.encode(password.value());
        return new PasswordHash(passwordEncoded);
    }
}
