package br.com.vitordiego.pedidos.estoque;

import br.com.vitordiego.pedidos.categoria.Categoria;
import br.com.vitordiego.pedidos.produto.Produto;
import br.com.vitordiego.pedidos.produto.TipoProduto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class EstoqueTest {

    private Estoque estoque;

    @BeforeEach
    void prepararEstoque() {

        Categoria categoria = new Categoria("Alimentos");

        Produto produto = new Produto(
                "Arroz",
                "Tio João",
                "1 kg",
                new BigDecimal("7.99"),
                TipoProduto.PERECIVEL,
                categoria,
                LocalDate.now().plusMonths(6)
        );

        estoque = new Estoque(produto, 100, 20, "A01");
    }

    @Test
    void deveAdicionarEstoque() {

        estoque.adicionarEstoque(50);

        assertEquals(150, estoque.getQuantidadeFisica());
    }

    @Test
    void deveReservarEstoque() {

        estoque.reservar(30);

        assertEquals(100, estoque.getQuantidadeFisica());
        assertEquals(30, estoque.getQuantidadeReservada());
        assertEquals(70, estoque.getQuantidadeDisponivel());
    }

    @Test
    void naoDeveReservarQuantidadeIndisponivel() {

        assertThrows(
                IllegalStateException.class,
                () -> estoque.reservar(101)
        );

        assertEquals(0, estoque.getQuantidadeReservada());
        assertEquals(100, estoque.getQuantidadeDisponivel());
    }

    @Test
    void deveLiberarReserva() {

        estoque.reservar(30);
        estoque.liberarReserva(10);

        assertEquals(20, estoque.getQuantidadeReservada());
        assertEquals(80, estoque.getQuantidadeDisponivel());
    }

    @Test
    void deveBaixarEstoque() {

        estoque.reservar(30);
        estoque.baixarEstoque(30);

        assertEquals(70, estoque.getQuantidadeFisica());
        assertEquals(0, estoque.getQuantidadeReservada());
        assertEquals(70, estoque.getQuantidadeDisponivel());
    }

    @Test
    void deveIdentificarNecessidadeDeReposicao() {

        estoque.reservar(80);

        assertTrue(estoque.precisaReposicao());
    }

    @Test
    void naoDeveAceitarQuantidadeNegativa() {

        assertThrows(
                IllegalArgumentException.class,
                () -> estoque.adicionarEstoque(-10)
        );
    }
}