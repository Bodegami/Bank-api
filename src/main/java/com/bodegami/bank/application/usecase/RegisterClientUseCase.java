package com.bodegami.bank.application.usecase;

import com.bodegami.bank.application.port.input.RegisterClientCommand;
import com.bodegami.bank.application.port.output.ClientRepositoryPort;
import com.bodegami.bank.application.port.output.PasswordHasherPort;
import com.bodegami.bank.core.domain.Client;
import com.bodegami.bank.application.port.input.RegisterClientUseCasePort;
import com.bodegami.bank.core.domain.Email;
import org.springframework.stereotype.Component;

@Component
public class RegisterClientUseCase implements RegisterClientUseCasePort {

    private final ClientRepositoryPort repository;
    private final PasswordHasherPort passwordHasherPort;

    public RegisterClientUseCase(ClientRepositoryPort repository,
                                 PasswordHasherPort passwordHasherPort) {
        this.repository = repository;
        this.passwordHasherPort = passwordHasherPort;
    }

    public Client register(RegisterClientCommand command) {
        var encodedPassword = this.passwordHasherPort.encode(command.password());

        Client client = Client.register(
                command.name(),
                command.lastName(),
                new Email(command.email().value()),
                encodedPassword
        );

        return this.repository.create(client);
    }
}
