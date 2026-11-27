package com.bodegami.bank.application.port.output;

import com.bodegami.bank.core.domain.Client;
import com.bodegami.bank.infrastructure.persistence.dto.ClientModel;

public interface ClientRepositoryPort {

    ClientModel create(Client client);

}
