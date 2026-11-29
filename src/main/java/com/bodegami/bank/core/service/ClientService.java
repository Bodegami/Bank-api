package com.bodegami.bank.core.service;

import com.bodegami.bank.application.port.input.ClientServicePort;
import com.bodegami.bank.application.port.input.RegisterClientCommand;
import com.bodegami.bank.core.domain.Client;
import org.springframework.stereotype.Component;

@Component
public class ClientService implements ClientServicePort {

    @Override
    public Client createClient(RegisterClientCommand command, String encodedPassword) {
        return new Client(
                command.name(),
                command.lastName(),
                command.email(),
                encodedPassword
        );
    }
}
