package com.bodegami.bank.application.usecase;

import com.bodegami.bank.application.port.input.RegisterClientCommand;
import com.bodegami.bank.application.port.output.ClientRepositoryPort;
import com.bodegami.bank.application.port.output.PasswordHasherPort;
import com.bodegami.bank.core.domain.Client;
import com.bodegami.bank.application.port.input.RegisterClientUseCasePort;
import com.bodegami.bank.application.port.input.ClientServicePort;
import org.springframework.stereotype.Component;

@Component
public class RegisterClientUseCase implements RegisterClientUseCasePort {

    private final ClientRepositoryPort repository;
    private final ClientServicePort clientService;
    private final PasswordHasherPort passwordHasherPort;

    public RegisterClientUseCase(ClientRepositoryPort repository,
                                 ClientServicePort clientService,
                                 PasswordHasherPort passwordHasherPort) {
        this.repository = repository;
        this.clientService = clientService;
        this.passwordHasherPort = passwordHasherPort;
    }

    public Client register(RegisterClientCommand command) {

        // chama o service para aplicar o hash da senha
        String encodedPassword = this.passwordHasherPort.encode(command.password());

        // chama o service do client para transformar numa entity
        Client client = this.clientService.createClient(command, encodedPassword);

        var result = this.repository.create(client);

        // transformar no response com mapper
        return new Client(
                result.id(),
                result.name(),
                result.lastName(),
                result.email(),
                result.password()
        );
    }
}
