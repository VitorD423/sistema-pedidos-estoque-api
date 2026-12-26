package br.com.vitordiego.pedidos.pedido;

import br.com.vitordiego.pedidos.categoria.Categoria;
import br.com.vitordiego.pedidos.produto.Produto;
import br.com.vitordiego.pedidos.produto.TipoProduto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ItemPedidoTest {

    private Produto produto;

    @BeforeEach
    void prepararProduto() {

        Categoria categoria = new Categoria("Alimentos");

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
    void deveCriarItemPedido() {

        ItemPedido item = new ItemPedido(produto, 10);

        assertEquals(produto, item.getProduto());
        assertEquals(10, item.getQuantidade());
        assertEquals(new BigDecimal("7.99"), item.getPrecoUnitario());
    }

    @Test
    void deveCalcularSubtotal() {

        ItemPedido item = new ItemPedido(produto, 10);

        assertEquals(
                new BigDecimal("79.90"),
                item.calcularSubtotal()
        );
    }

    @Test
    void devePreservarPrecoOriginal() {

        ItemPedido item = new ItemPedido(produto, 10);

        produto.alterarPreco(new BigDecimal("12.99"));

        assertEquals(new BigDecimal("7.99"), item.getPrecoUnitario());
        assertEquals(new BigDecimal("79.90"), item.calcularSubtotal());
    }

    @Test
    void deveAlterarQuantidade() {

        ItemPedido item = new ItemPedido(produto, 10);

        item.alterarQuantidade(20);

        assertEquals(20, item.getQuantidade());
        assertEquals(new BigDecimal("159.80"), item.calcularSubtotal());
    }

    @Test
    void naoDeveAceitarQuantidadeZero() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new ItemPedido(produto, 0)
        );
    }

    @Test
    void naoDeveAceitarQuantidadeNegativa() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new ItemPedido(produto, -5)
        );
    }

    @Test
    void naoDeveAceitarProdutoNulo() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new ItemPedido(null, 10)
        );
    }

    @Test
    void naoDeveAceitarProdutoInativo() {

        produto.desativar();

        assertThrows(
                IllegalStateException.class,
                () -> new ItemPedido(produto, 10)
        );
    }

    @Test
    void naoDeveAlterarQuantidadeParaZero() {

        ItemPedido item = new ItemPedido(produto, 10);

        assertThrows(
                IllegalArgumentException.class,
                () -> item.alterarQuantidade(0)
        );

        assertEquals(10, item.getQuantidade());
    }
}