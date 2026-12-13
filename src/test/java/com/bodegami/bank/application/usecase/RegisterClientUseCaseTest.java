package com.bodegami.bank.application.usecase;

import com.bodegami.bank.core.domain.Email;
import com.bodegami.bank.core.domain.RawPassword;
import com.bodegami.bank.application.port.input.RegisterClientCommand;
import com.bodegami.bank.application.port.output.ClientRepositoryPort;
import com.bodegami.bank.application.port.output.PasswordHasherPort;
import com.bodegami.bank.core.domain.Client;
import com.bodegami.bank.core.domain.PasswordHash;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegisterClientUseCaseTest {

    private static final String HASHED = "hashed";
    private static final String PASSWORD = "raw-value";
    private static final String NAME = "Dev";
    private static final String LAST_NAME = "Test";
    private static final String EMAIL = "devtest@email.com";

    @Mock
    private ClientRepositoryPort repository;

    @Mock
    private PasswordHasherPort passwordHasher;

    @InjectMocks
    private RegisterClientUseCase useCase;

    @BeforeEach
    void setUp() {
        when(passwordHasher.encode(new RawPassword(PASSWORD))).thenReturn(new PasswordHash(HASHED));
    }

    @Test
    void givenValidCommand_whenRegister_thenPersistsHashInsteadOfRawPassword() {
        var command = this.createCommand(EMAIL);

        useCase.register(command);

        var captor = ArgumentCaptor.forClass(Client.class);
        verify(repository).create(captor.capture());
        assertEquals(HASHED, captor.getValue().passwordHash().value());
    }

    @Test
    void givenMixedCaseEmail_whenRegister_thenPersistsLowercaseEmail() {
        var email = "DeVtESt@EmAiL.coM";
        var command = this.createCommand(email);

        useCase.register(command);

        var captor = ArgumentCaptor.forClass(Client.class);
        verify(repository).create(captor.capture());
        assertNotEquals(email, captor.getValue().email().value());
        assertEquals(email.toLowerCase(Locale.ROOT), captor.getValue().email().value());
    }

    private RegisterClientCommand createCommand(String email) {
        return new RegisterClientCommand(
                NAME, LAST_NAME, new Email(email), new RawPassword(PASSWORD)
        );
    }
}