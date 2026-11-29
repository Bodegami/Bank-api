package com.bodegami.bank.application.usecase;

import com.bodegami.bank.application.port.input.RegisterClientCommand;
import com.bodegami.bank.application.port.output.ClientRepositoryPort;
import com.bodegami.bank.application.port.output.PasswordHasherPort;
import com.bodegami.bank.core.domain.Client;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegisterClientUseCaseTest {

    private static final String HASHED = "hashed";
    private static final String PASSWORD = "raw-password";
    private static final String NAME = "Dev";
    private static final String LAST_NAME = "Test";

    @Mock
    private ClientRepositoryPort repository;

    @Spy
    private PasswordHasherPort passwordHasher;

    @InjectMocks
    private RegisterClientUseCase useCase;

    @BeforeEach
    void setUp() {
        when(passwordHasher.encode(anyString())).thenReturn(HASHED);
    }

    @Test
    void givenValidCommand_whenRegister_thenPersistsHashInsteadOfRawPassword() {
        var command = this.createCommand(NAME, LAST_NAME, "devtest@email.com", PASSWORD);

        useCase.register(command);

        var captor = ArgumentCaptor.forClass(Client.class);
        verify(repository).create(captor.capture());
        assertEquals(HASHED, captor.getValue().password().password());
    }

    @Test
    void givenMixedCaseEmail_whenRegister_thenPersistsLowercaseEmail() {
        var email = "DeVtESt@EmAiL.coM";
        var command = this.createCommand(NAME, LAST_NAME, email, PASSWORD);

        useCase.register(command);

        var captor = ArgumentCaptor.forClass(Client.class);
        verify(repository).create(captor.capture());
        assertNotEquals(email, captor.getValue().email());
        assertEquals(email.toLowerCase(Locale.ROOT), captor.getValue().email());
    }

    private RegisterClientCommand createCommand(String name, String lastName, String email, String password) {
        return new RegisterClientCommand(
                name, lastName, email, password
        );
    }
}