package com.bodegami.bank.application.port.output;

import com.bodegami.bank.core.domain.Client;
import com.bodegami.bank.infrastructure.persistence.ClientRepository;
import com.bodegami.bank.infrastructure.persistence.dto.ClientModel;
import org.springframework.stereotype.Component;

@Component
public class ClientRepositoryAdapter implements ClientRepositoryPort {

    private final ClientRepository repository;

    public ClientRepositoryAdapter(ClientRepository repository) {
        this.repository = repository;
    }

    @Override
    public ClientModel create(Client client) {

        ClientModel model = new ClientModel(
                client.name(),
                client.lastName(),
                client.email(),
                client.password()
        );

        return this.repository.save(model);
    }
}
