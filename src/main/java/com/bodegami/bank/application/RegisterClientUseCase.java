package com.bodegami.bank.application;

import com.bodegami.bank.application.port.output.ClientRepositoryPort;
import com.bodegami.bank.core.domain.Client;
import com.bodegami.bank.infrastructure.web.controller.dto.NewClientRequest;
import com.bodegami.bank.infrastructure.web.controller.dto.NewClientResponse;
import com.bodegami.bank.infrastructure.web.port.RegisterClientUseCasePort;
import org.springframework.stereotype.Component;

@Component
public class RegisterClientUseCase implements RegisterClientUseCasePort {

    private final ClientRepositoryPort repository;

    public RegisterClientUseCase(ClientRepositoryPort repository) {
        this.repository = repository;
    }

    public NewClientResponse register(NewClientRequest request) {

        // chama o service para aplicar o hash da senha

        // chama o service do client para transformar numa entity

        var client = new Client(
                request.name(),
                request.lastName(),
                request.email(),
                request.password()
        );

        var result = this.repository.create(client);

        // transformar no response com mapper
        return new NewClientResponse(
                result.id(),
                result.name(),
                result.lastName(),
                result.email()
        );
    }
}
