package com.bodegami.bank.infrastructure.persistence.adapter;

import com.bodegami.bank.application.port.output.ClientRepositoryPort;
import com.bodegami.bank.core.domain.Client;
import com.bodegami.bank.core.domain.PasswordHash;
import com.bodegami.bank.core.exception.EmailAlreadyRegisteredException;
import com.bodegami.bank.infrastructure.persistence.ClientRepository;
import com.bodegami.bank.infrastructure.persistence.dto.ClientModel;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;


@Component
public class ClientRepositoryAdapter implements ClientRepositoryPort {

    private static final String UNIQUE_EMAIL_VIOLATION = "The e-mail '%s' already exists!";
    private final ClientRepository repository;

    public ClientRepositoryAdapter(ClientRepository repository) {
        this.repository = repository;
    }

    @Override
    public Client create(Client client) {

        try {
            ClientModel model = new ClientModel(
                    client.name(),
                    client.lastName(),
                    client.email(),
                    client.passwordHash().value()
            );

            model = this.repository.save(model);

            return new Client(
                    model.getId(),
                    model.getName(),
                    model.getLastName(),
                    model.getEmail(),
                    new PasswordHash(
                            model.getPassword()
                    )
            );
        }
        catch (DataIntegrityViolationException e) {
            throw new EmailAlreadyRegisteredException(String.format(UNIQUE_EMAIL_VIOLATION,
                    client.email()), e);
        }
    }
}
