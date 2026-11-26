package com.bodegami.bank.api.controller;

import com.bodegami.bank.api.dto.NewClientRequest;
import com.bodegami.bank.api.dto.NewClientResponse;
import com.bodegami.bank.domain.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/client")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @PostMapping("/new")
    public ResponseEntity<NewClientResponse> newClient(@Valid @RequestBody NewClientRequest request) {

        var result = this.clientService.clientRegistration(request);
        var uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(result.id()).toUri();

        return ResponseEntity.created(uri).body(result);
    }
}
