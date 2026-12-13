package com.bodegami.bank.infrastructure.web.controller;

import com.bodegami.bank.application.port.input.RegisterClientCommand;
import com.bodegami.bank.application.port.input.RegisterClientUseCasePort;
import com.bodegami.bank.core.domain.Client;
import com.bodegami.bank.application.port.input.RawEmail;
import com.bodegami.bank.core.domain.Email;
import com.bodegami.bank.core.domain.PasswordHash;
import com.bodegami.bank.application.port.input.RawPassword;
import com.bodegami.bank.core.exception.EmailAlreadyRegisteredException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClientController.class)
class ClientControllerTest {
    private static final String NAME = "Dev";
    private static final String LAST_NAME = "Test";
    private static final String EMAIL = "devtest@email.com";
    private static final String PASSWORD = "password";

    @Autowired
    MockMvc mvc;
    @MockitoBean
    RegisterClientUseCasePort useCase;

    @Test
    void givenValidRequest_whenPost_thenReturns201WithLocation() throws Exception {
        when(useCase.register(any()))
                .thenReturn(new Client(1L, NAME, LAST_NAME, new Email(EMAIL), new PasswordHash(PASSWORD)));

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
    void givenInvalidEmailRequest_whenPost_thenReturns400WithError() throws Exception {
        var invalidEmail = "invalidEmail@emailcom";
        String input = this.createJsonBody(NAME, LAST_NAME, invalidEmail, PASSWORD);

        mvc.perform(post("/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(input))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Invalid email!"))
                .andExpect(jsonPath("$.message")
                        .value("Invalid Email format! Please, send a valid email format!"));
    }

    @Test
    void givenAlreadyRegisteredEmail_whenPost_thenReturns409WithError() throws Exception {
        String input = this.createJsonBody(NAME, LAST_NAME, EMAIL, PASSWORD);

        String expectedMessage = String.format("The e-mail '%s' already exists!", EMAIL);
        doThrow(new EmailAlreadyRegisteredException(expectedMessage, new Throwable("Data Integrity Violation!")))
                .when(useCase)
                .register(new RegisterClientCommand(NAME, LAST_NAME, new RawEmail(EMAIL), new RawPassword(PASSWORD)));

        mvc.perform(post("/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(input))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Email already exists!"))
                .andExpect(jsonPath("$.message").value(expectedMessage));
    }

    @ParameterizedTest
    @MethodSource("provideParametersForRequest")
    void givenAnInvalidParameter_whenPost_thenReturns400WithError(String name, String lastName, String rawEmail, String password) throws Exception {
        String input = this.createJsonBody(name, lastName, rawEmail, password);

        mvc.perform(post("/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(input))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Invalid parameters"));
        verifyNoInteractions(useCase);
    }

    private static Stream<Arguments> provideParametersForRequest() {
        return Stream.of(
                Arguments.of("", LAST_NAME, EMAIL, PASSWORD),
                Arguments.of("       ", LAST_NAME, EMAIL, PASSWORD),
                Arguments.of("a".repeat(31), LAST_NAME, EMAIL, PASSWORD),
                Arguments.of("a".repeat(1), LAST_NAME, EMAIL, PASSWORD),
                Arguments.of(null, LAST_NAME, EMAIL, PASSWORD),
                Arguments.of(NAME, "", EMAIL, PASSWORD),
                Arguments.of(NAME, "       ", EMAIL, PASSWORD),
                Arguments.of(NAME, "a".repeat(51), EMAIL, PASSWORD),
                Arguments.of(NAME, "a".repeat(1), EMAIL, PASSWORD),
                Arguments.of(NAME, null, EMAIL, PASSWORD),
                Arguments.of(NAME, LAST_NAME, "", PASSWORD),
                Arguments.of(NAME, LAST_NAME, "      ", PASSWORD),
                Arguments.of(NAME, LAST_NAME, "a@b.co", PASSWORD),
                Arguments.of(NAME, LAST_NAME, "a@" + "b".repeat(50) + "." + "c".repeat(45) + ".com", PASSWORD),
                Arguments.of(NAME, LAST_NAME, null, PASSWORD),
                Arguments.of(NAME, LAST_NAME, "invalid_emailemail.com.br", PASSWORD),
                Arguments.of(NAME, LAST_NAME, EMAIL, ""),
                Arguments.of(NAME, LAST_NAME, EMAIL, "      "),
                Arguments.of(NAME, LAST_NAME, EMAIL, null),
                Arguments.of(NAME, LAST_NAME, EMAIL, "a".repeat(255)),
                Arguments.of(NAME, LAST_NAME, EMAIL, "a".repeat(7))
        );
    }

    private static String q(String v) {
        return v == null ? "null" : "\"" + v + "\"";
    }

    private String createJsonBody(String name, String lastName, String email, String password) {
        return """
            {"name":%s,"lastName":%s,"email":%s,"password":%s}
            """.formatted(q(name), q(lastName), q(email), q(password));
    }
}