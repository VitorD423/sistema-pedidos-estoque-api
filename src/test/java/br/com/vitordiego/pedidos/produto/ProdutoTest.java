package br.com.vitordiego.pedidos.produto;

import br.com.vitordiego.pedidos.categoria.Categoria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ProdutoTest {

    private Categoria categoria;
    private Produto produto;

    @BeforeEach
    void prepararProduto() {

        categoria = new Categoria("Alimentos");

        produto = new Produto(
                "Arroz",
                "Tio João",
                "1 kg",
                new BigDecimal("7.99"),
                TipoProduto.PERECIVEL,
                categoria,
                LocalDate.now().plusMonths(6)
        );
    }

    @Test
    void deveCriarProdutoAtivo() {

        assertNotNull(produto);
        assertTrue(produto.isAtivo());
        assertEquals("Arroz", produto.getNome());
        assertEquals(StatusProduto.ATIVO, produto.getStatus());
    }

    @Test
    void deveAlterarPreco() {

        produto.alterarPreco(new BigDecimal("9.99"));

        assertEquals(
                new BigDecimal("9.99"),
                produto.getPreco()
        );
    }

    @Test
    void naoDeveAceitarPrecoZero() {

        assertThrows(
                IllegalArgumentException.class,
                () -> produto.alterarPreco(BigDecimal.ZERO)
        );
    }

    @Test
    void naoDeveAceitarPrecoNegativo() {

        assertThrows(
                IllegalArgumentException.class,
                () -> produto.alterarPreco(new BigDecimal("-5.00"))
        );
    }

    @Test
    void deveDesativarProduto() {

        produto.desativar();

        assertFalse(produto.isAtivo());
        assertEquals(StatusProduto.INATIVO, produto.getStatus());
    }

    @Test
    void deveReativarProduto() {

        produto.desativar();
        produto.ativar();

        assertTrue(produto.isAtivo());
    }

    @Test
    void naoDeveCriarProdutoSemNome() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Produto(
                        "",
                        "Tio João",
                        "1 kg",
                        new BigDecimal("7.99"),
                        TipoProduto.PERECIVEL,
                        categoria,
                        LocalDate.now().plusMonths(6)
                )
        );
    }

    @Test
    void naoDeveCriarPerecivelSemValidade() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Produto(
                        "Arroz",
                        "Tio João",
                        "1 kg",
                        new BigDecimal("7.99"),
                        TipoProduto.PERECIVEL,
                        categoria,
                        null
                )
        );
    }

    @Test
    void naoDeveCriarProdutoPerecivelVencido() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Produto(
                        "Arroz",
                        "Tio João",
                        "1 kg",
                        new BigDecimal("7.99"),
                        TipoProduto.PERECIVEL,
                        categoria,
                        LocalDate.now().minusDays(1)
                )
        );
    }
}