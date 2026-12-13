package com.bodegami.bank.infrastructure.web.controller;

import com.bodegami.bank.application.port.input.RawEmail;
import com.bodegami.bank.application.port.input.RawPassword;
import com.bodegami.bank.application.port.input.RegisterClientCommand;
import com.bodegami.bank.infrastructure.web.controller.dto.NewClientRequest;
import com.bodegami.bank.infrastructure.web.controller.dto.NewClientResponse;
import com.bodegami.bank.application.port.input.RegisterClientUseCasePort;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/clients")
public class ClientController {

    private final RegisterClientUseCasePort useCase;

    public ClientController(RegisterClientUseCasePort useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    public ResponseEntity<NewClientResponse> newClient(@Valid @RequestBody NewClientRequest request) {

        var command = new RegisterClientCommand(
                request.name(),
                request.lastName(),
                new RawEmail(request.email()),
                new RawPassword(request.password())
        );

        var result = this.useCase.register(command);

        var response = new NewClientResponse(
                result.id(),
                result.name(),
                result.lastName(),
                result.email().value()
        );

        var uri = ServletUriComponentsBuilder.
                fromCurrentRequest().
                path("/{id}").
                buildAndExpand(response.id()).
                toUri();

        return ResponseEntity.created(uri).body(response);
    }
}
