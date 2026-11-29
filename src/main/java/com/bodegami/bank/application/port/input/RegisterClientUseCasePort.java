package com.bodegami.bank.application.port.input;

import com.bodegami.bank.core.domain.Client;

public interface RegisterClientUseCasePort {

    Client register(RegisterClientCommand command);
}
