package com.bodegami.bank.infrastructure.persistence.adapter;

import com.bodegami.bank.core.domain.Email;
import com.bodegami.bank.application.port.output.ClientRepositoryPort;
import com.bodegami.bank.core.domain.Client;
import com.bodegami.bank.core.domain.PasswordHash;
import com.bodegami.bank.core.exception.EmailAlreadyRegisteredException;
import com.bodegami.bank.infrastructure.persistence.ClientRepository;
import com.bodegami.bank.infrastructure.persistence.dto.ClientModel;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.util.Locale;


@Component
public class ClientRepositoryAdapter implements ClientRepositoryPort {

    private static final String UNIQUE_EMAIL_VIOLATION = "The e-mail '%s' already exists!";
    private static final String EMAIL_ALREADY_EXISTS = "uk_client_email";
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
                    client.email().value(),
                    client.passwordHash().value()
            );

            model = this.repository.save(model);

            return new Client(
                    model.getId(),
                    model.getName(),
                    model.getLastName(),
                    new Email(model.getEmail()),
                    new PasswordHash(
                            model.getPassword()
                    )
            );
        }
        catch (DataIntegrityViolationException ex) {
            if (ex.getMessage().toLowerCase(Locale.ROOT).contains(EMAIL_ALREADY_EXISTS)) {
                throw new EmailAlreadyRegisteredException(String.format(UNIQUE_EMAIL_VIOLATION,
                        client.email()), ex);
            }

            throw ex;
        }
    }
}
