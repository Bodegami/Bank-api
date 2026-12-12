package com.bodegami.bank.infrastructure.web.controller;

import com.bodegami.bank.application.port.input.RegisterClientCommand;
import com.bodegami.bank.application.port.input.RegisterClientUseCasePort;
import com.bodegami.bank.core.domain.Client;
import com.bodegami.bank.core.domain.PasswordHash;
import com.bodegami.bank.core.domain.RawPassword;
import com.bodegami.bank.core.exception.EmailAlreadyRegisteredException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClientController.class)
class ClientControllerTest {
    private static final String NAME = "Dev";
    private static final String LAST_NAME = "Bodegami";
    private static final String EMAIL = "devbodegami@email.com";
    private static final String PASSWORD = "password";

    @Autowired
    MockMvc mvc;
    @MockitoBean
    RegisterClientUseCasePort useCase;

    @Test
    void givenValidRequest_whenPost_thenReturns201WithLocation() throws Exception {
        when(useCase.register(any())).thenReturn(new Client(1L, NAME, LAST_NAME, EMAIL, new PasswordHash(PASSWORD)));

        String input = this.createJsonBody(NAME, LAST_NAME, EMAIL, PASSWORD);

        mvc.perform(post("/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(input))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/clients/1"))
                .andExpect(jsonPath("$.name").value(NAME))
                .andExpect(jsonPath("$.lastName").value(LAST_NAME))
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void givenInvalidPasswordRequest_whenPost_thenReturns400WithError() throws Exception {
        var invalidPassword = "あ".repeat(25);
        String input = this.createJsonBody(NAME, LAST_NAME, EMAIL, invalidPassword);

        mvc.perform(post("/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(input))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Invalid password!"))
                .andExpect(jsonPath("$.message").value("Password invalid, try another password!"));
    }

    @Test
    void givenAlreadyRegisteredEmail_whenPost_thenReturns409WithError() throws Exception {
        String input = this.createJsonBody(NAME, LAST_NAME, EMAIL, PASSWORD);

        String expectedMessage = String.format("The e-mail '%s' already exists!", EMAIL);
        doThrow(new EmailAlreadyRegisteredException(expectedMessage, new Throwable("Data Integrity Violation!")))
                .when(useCase)
                .register(new RegisterClientCommand(NAME, LAST_NAME, EMAIL, new RawPassword(PASSWORD)));

        mvc.perform(post("/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(input))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Email already exists!"))
                .andExpect(jsonPath("$.message").value(expectedMessage));
    }

    private String createJsonBody(String name, String lastName, String email, String password) {
        return """
            {"name":"%s","lastName":"%s","email":"%s","password":"%s"}
            """.formatted(name, lastName, email, password);
    }
}