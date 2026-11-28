package com.bodegami.bank.application.port.output;

import com.bodegami.bank.core.domain.Client;

public interface ClientRepositoryPort {

    Client create(Client client);

}
