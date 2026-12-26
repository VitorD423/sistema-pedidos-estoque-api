package br.com.vitordiego.pedidos.cliente;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnderecoTest {

    @Test
    void deveNormalizarCep() {

        Endereco endereco = criarEndereco(
                "50000-000", "Rua Teste", "100", "PE"
        );

        assertEquals("50000000", endereco.getCep());
    }

    @Test
    void deveNormalizarEstado() {

        Endereco endereco = criarEndereco(
                "50000-000", "Rua Teste", "100", "pe"
        );

        assertEquals("PE", endereco.getEstado());
    }

    @Test
    void naoDeveAceitarCepInvalido() {

        assertThrows(
                IllegalArgumentException.class,
                () -> criarEndereco("123", "Rua Teste", "100", "PE")
        );
    }

    @Test
    void naoDeveAceitarRuaVazia() {

        assertThrows(
                IllegalArgumentException.class,
                () -> criarEndereco("50000-000", "", "100", "PE")
        );
    }

    @Test
    void naoDeveAceitarNumeroVazio() {

        assertThrows(
                IllegalArgumentException.class,
                () -> criarEndereco("50000-000", "Rua Teste", "", "PE")
        );
    }

    @Test
    void naoDeveAceitarEstadoInvalido() {

        assertThrows(
                IllegalArgumentException.class,
                () -> criarEndereco(
                        "50000-000", "Rua Teste", "100", "Pernambuco"
                )
        );
    }

    @Test
    void deveConsiderarEnderecosIguais() {

        Endereco primeiro = criarEndereco(
                "50000-000", "Rua Teste", "100", "PE"
        );

        Endereco segundo = criarEndereco(
                "50000000", "Rua Teste", "100", "pe"
        );

        assertEquals(primeiro, segundo);
        assertEquals(primeiro.hashCode(), segundo.hashCode());
    }

    private Endereco criarEndereco(
            String cep, String rua, String numero, String estado) {

        return new Endereco(
                cep,
                rua,
                numero,
                "Casa",
                "Centro",
                "Recife",
                estado
        );
    }
}