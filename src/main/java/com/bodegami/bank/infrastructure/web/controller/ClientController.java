package com.bodegami.bank.infrastructure.web.controller;

import com.bodegami.bank.infrastructure.web.controller.dto.NewClientRequest;
import com.bodegami.bank.infrastructure.web.controller.dto.NewClientResponse;
import com.bodegami.bank.infrastructure.web.port.RegisterClientUseCasePort;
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

        var result = this.useCase.register(request);
        var uri = ServletUriComponentsBuilder.
                fromCurrentRequest().
                path("/{id}").
                buildAndExpand(result.id()).
                toUri();

        return ResponseEntity.created(uri).body(result);
    }
}
