package com.bodegami.bank.infrastructure.web.port;

import com.bodegami.bank.infrastructure.web.controller.dto.NewClientRequest;
import com.bodegami.bank.infrastructure.web.controller.dto.NewClientResponse;

public interface RegisterClientUseCasePort {

    NewClientResponse register(NewClientRequest request);
}
