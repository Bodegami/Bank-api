package com.bodegami.bank.infrastructure.persistence.adapter;

import com.bodegami.bank.core.domain.Client;
import com.bodegami.bank.core.domain.PasswordHash;
import com.bodegami.bank.core.exception.EmailAlreadyRegisteredException;
import com.bodegami.bank.infrastructure.persistence.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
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

    private final ClientRepository repository;
    private final ClientRepositoryAdapter adapter;

    ClientRepositoryAdapterTest(ClientRepository repository, ClientRepositoryAdapter adapter) {
        this.repository = repository;
        this.adapter = adapter;
    }

    @BeforeEach
    void setUp() {
        this.repository.flush();
    }

    @Test
    void givenAEmailAlreadyExists_whenCreate_shouldThrownEmailAlreadyRegisteredException() {
        Client client_1 = this.createClient(NAME, LAST_NAME, EMAIL,PASSWORD);
        Client result_1 = adapter.create(client_1);

        Client client_2 = this.createClient(
                "dev",
                "test",
                EMAIL,
                "password_hashed_2"
        );

        assertThrows(EmailAlreadyRegisteredException.class, () -> adapter.create(client_2));
    }

    @Test
    void givenAInvalidName_whenCreate_shouldThrownException() {
        String invalidNameWith31Caracteres = "abcde_fghij_lmnop_qrstu_vxyzw_ABCDE";

        Client client_1 = this.createClient(invalidNameWith31Caracteres, LAST_NAME, EMAIL,PASSWORD);

        assertThrows(RuntimeException.class, () -> adapter.create(client_1));
    }

    private Client createClient(String name, String lastName, String email, String password) {
        return new Client(
                null,
                name,
                lastName,
                email,
                new PasswordHash(password)
        );
    }

}