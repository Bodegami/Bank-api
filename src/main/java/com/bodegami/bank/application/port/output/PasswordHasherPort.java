package com.bodegami.bank.application.port.output;

import com.bodegami.bank.application.port.input.RawPassword;
import com.bodegami.bank.core.domain.PasswordHash;

public interface PasswordHasherPort {
    PasswordHash encode(RawPassword password);
}
