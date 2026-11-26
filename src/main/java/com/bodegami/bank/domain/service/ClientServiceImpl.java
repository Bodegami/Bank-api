package com.bodegami.bank.domain.service;

import com.bodegami.bank.api.dto.NewClientRequest;
import com.bodegami.bank.api.dto.NewClientResponse;
import com.bodegami.bank.domain.model.Client;
import com.bodegami.bank.infrastructure.dto.ClientModel;
import com.bodegami.bank.infrastructure.repository.ClientRepository;
import org.springframework.stereotype.Component;

@Component
public class ClientServiceImpl implements ClientService {

    private static final String CLIENT_REGISTRATION_CONFIRMED = "Client registration confirmed!";
    private final ClientRepository repository;

    public ClientServiceImpl(ClientRepository repository) {
        this.repository = repository;
    }

    public NewClientResponse clientRegistration(NewClientRequest request) {

        var client = new Client(
                request.name(),
                request.lastName(),
                request.email(),
                request.password()
        );

        ClientModel result = repository.save(new ClientModel(
                client.name(),
                client.lastName(),
                client.email(),
                client.password()
        ));

        return new NewClientResponse(result.getId(), CLIENT_REGISTRATION_CONFIRMED);
    }
}
