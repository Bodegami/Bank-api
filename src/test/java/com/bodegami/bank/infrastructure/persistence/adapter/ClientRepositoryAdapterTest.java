package com.bodegami.bank.infrastructure.persistence.adapter;

import com.bodegami.bank.core.domain.Client;
import com.bodegami.bank.core.domain.PasswordHash;
import com.bodegami.bank.core.exception.EmailAlreadyRegisteredException;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.TestConstructor;

import static org.junit.jupiter.api.Assertions.assertThrows;


@DataJpaTest
@Import(ClientRepositoryAdapter.class)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class ClientRepositoryAdapterTest {

    private static final String NAME = "dev";
    private static final String LAST_NAME = "test";
    private static final String EMAIL = "dev_test@email.com";
    private static final String PASSWORD = "password_hashed";

    private final ClientRepositoryAdapter adapter;

    ClientRepositoryAdapterTest(ClientRepositoryAdapter adapter) {
        this.adapter = adapter;
    }

    @Test
    void givenAnExistingEmail_whenCreate_thenThrowsEmailAlreadyRegisteredException() {
        Client client = this.createClient(NAME);
        adapter.create(client);

        assertThrows(EmailAlreadyRegisteredException.class, () -> adapter.create(client));
    }

    @Test
    void givenATooLongName_whenCreate_thenThrowsDataIntegrityViolationException() {
        String invalidNameWith31Chars = "a".repeat(31);
        Client client = this.createClient(invalidNameWith31Chars);

        assertThrows(DataIntegrityViolationException.class, () -> adapter.create(client));
    }

    private Client createClient(String name) {
        return new Client(
                null,
                name,
                ClientRepositoryAdapterTest.LAST_NAME,
                ClientRepositoryAdapterTest.EMAIL,
                new PasswordHash(ClientRepositoryAdapterTest.PASSWORD)
        );
    }
}