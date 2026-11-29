package com.bodegami.bank.application.port.input;

import com.bodegami.bank.core.domain.Client;

public interface ClientServicePort {
    Client createClient(RegisterClientCommand command, String encodedPassword);
}
