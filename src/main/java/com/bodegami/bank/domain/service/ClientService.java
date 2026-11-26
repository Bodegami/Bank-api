package com.bodegami.bank.domain.service;

import com.bodegami.bank.api.dto.NewClientRequest;
import com.bodegami.bank.api.dto.NewClientResponse;

public interface ClientService {

    NewClientResponse clientRegistration(NewClientRequest request);
}
