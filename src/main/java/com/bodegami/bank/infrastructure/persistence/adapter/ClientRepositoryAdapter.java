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
    public Client create(Client client) {

        ClientModel model = new ClientModel(
                client.name(),
                client.lastName(),
                client.email(),
                client.password()
        );

        model = this.repository.save(model);

        return new Client(
                model.getId(),
                model.getName(),
                model.getLastName(),
                model.getEmail(),
                model.getPassword()
        );
    }
}
