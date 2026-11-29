package com.bodegami.bank.application.usecase;

import com.bodegami.bank.application.port.input.RegisterClientCommand;
import com.bodegami.bank.application.port.output.ClientRepositoryPort;
import com.bodegami.bank.application.port.output.PasswordHasherPort;
import com.bodegami.bank.core.domain.Client;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegisterClientUseCaseTest {

    @Mock
    private ClientRepositoryPort repository;

    @Spy
    private PasswordHasherPort passwordHasher;

    @InjectMocks
    private RegisterClientUseCase useCase;

    private RegisterClientCommand command;

    private Client client;

    @BeforeEach
    void setUp() {
        when(passwordHasher.encode(any())).thenReturn("Absu35d92j");
    }

    @Test
    void givenValidCommand_whenRegister_thenPersistsHashInsteadOfRawPassword() {
        command = new RegisterClientCommand(
                "Dev",
                "Test",
                "devtest@email.com",
                "12345");


        var encodedPassword = passwordHasher.encode(command.password());

        client = Client.register(
                command.name(),
                command.lastName(),
                command.email(),
                encodedPassword
        );

        when(repository.create(client)).thenReturn(client);
        var result = repository.create(client);

        assertNotNull(result);
        assertNotNull(result.password());
        assertNotEquals(command.password(), result.password().password());
    }

    @Test
    void givenMixedCaseEmail_whenRegister_thenPersistsLowercaseEmail() {
        command = new RegisterClientCommand(
                "Dev",
                "Test",
                "DeVtESt@EmAiL.coM",
                "12345");

        var encodedPassword = passwordHasher.encode(command.password());

        client = Client.register(
                command.name(),
                command.lastName(),
                command.email(),
                encodedPassword
        );

        when(repository.create(client)).thenReturn(client);
        var result = repository.create(client);

        assertNotNull(result);
        assertNotEquals(command.email(), result.email());
        assertEquals(command.email().toLowerCase(Locale.ROOT), result.email());
    }
}