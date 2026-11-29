package com.bodegami.bank.application.usecase;

import com.bodegami.bank.application.port.input.RegisterClientCommand;
import com.bodegami.bank.application.port.output.ClientRepositoryPort;
import com.bodegami.bank.application.port.output.PasswordHasherPort;
import com.bodegami.bank.core.domain.Client;
import com.bodegami.bank.application.port.input.RegisterClientUseCasePort;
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
        String encodedPassword = this.passwordHasherPort.encode(command.password());

        Client client = Client.register(
                command.name(),
                command.lastName(),
                command.email(),
                encodedPassword
        );

        var result = this.repository.create(client);

        return new Client(
                result.id(),
                result.name(),
                result.lastName(),
                result.email(),
                result.password()
        );
    }
}
