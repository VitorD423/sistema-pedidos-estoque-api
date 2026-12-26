package br.com.vitordiego.pedidos.cliente;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClienteTest {

    private Cliente cliente;

    @BeforeEach
    void prepararCliente() {

        cliente = new Cliente(
                "Cliente Teste",
                "52998224725",
                "cliente@example.com",
                "81900000000"
        );
    }

    @Test
    void deveCriarCliente() {

        assertEquals("Cliente Teste", cliente.getNomeCompleto());
        assertEquals("52998224725", cliente.getCpf());
        assertTrue(cliente.getEnderecos().isEmpty());
    }

    @Test
    void naoDeveCriarClienteSemNome() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Cliente(
                        "",
                        "52998224725",
                        "cliente@example.com",
                        "81900000000"
                )
        );
    }

    @Test
    void naoDeveAceitarCpfInvalido() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Cliente(
                        "Cliente Teste",
                        "11111111111",
                        "cliente@example.com",
                        "81900000000"
                )
        );
    }

    @Test
    void naoDeveAceitarEmailInvalido() {

        assertThrows(
                IllegalArgumentException.class,
                () -> cliente.alterarEmail("email-invalido")
        );
    }

    @Test
    void deveAlterarNome() {

        cliente.alterarNome("Novo Nome");

        assertEquals("Novo Nome", cliente.getNomeCompleto());
    }

    @Test
    void deveAlterarEmail() {

        cliente.alterarEmail("novo@example.com");

        assertEquals("novo@example.com", cliente.getEmail());
    }

    @Test
    void deveAlterarTelefone() {

        cliente.alterarTelefone("81911111111");

        assertEquals("81911111111", cliente.getTelefone());
    }

    @Test
    void deveAdicionarEndereco() {

        Endereco endereco = criarEndereco();

        cliente.adicionarEndereco(endereco);

        assertEquals(1, cliente.getEnderecos().size());
        assertEquals(endereco, cliente.getEnderecos().get(0));
    }

    @Test
    void deveRemoverEndereco() {

        cliente.adicionarEndereco(criarEndereco());

        cliente.removerEndereco(0);

        assertTrue(cliente.getEnderecos().isEmpty());
    }

    @Test
    void naoDeveAdicionarEnderecoNulo() {

        assertThrows(
                IllegalArgumentException.class,
                () -> cliente.adicionarEndereco(null)
        );
    }

    private Endereco criarEndereco() {

        return new Endereco(
                "50000-000",
                "Rua Teste",
                "100",
                "Casa",
                "Centro",
                "Recife",
                "PE"
        );
    }
}