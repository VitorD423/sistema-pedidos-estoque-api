package br.com.vitordiego.pedidos.pedido;

import br.com.vitordiego.pedidos.categoria.Categoria;
import br.com.vitordiego.pedidos.cliente.Cliente;
import br.com.vitordiego.pedidos.produto.Produto;
import br.com.vitordiego.pedidos.produto.TipoProduto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PedidoTest {

    private Pedido pedido;
    private Produto produto;

    @BeforeEach
    void prepararPedido() {

        Cliente cliente = new Cliente(
                "Cliente Teste",
                "52998224725",
                "cliente@example.com",
                "81900000000"
        );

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

        pedido = new Pedido(cliente);
    }

    @Test
    void deveCriarPedidoPendente() {

        assertEquals(StatusPedido.PENDENTE, pedido.getStatus());
        assertTrue(pedido.getItens().isEmpty());
        assertEquals(BigDecimal.ZERO, pedido.calcularTotal());
    }

    @Test
    void deveAdicionarItemECalcularTotal() {

        pedido.adicionarItem(new ItemPedido(produto, 10));

        assertEquals(1, pedido.getItens().size());
        assertEquals(
                new BigDecimal("79.90"),
                pedido.calcularTotal()
        );
    }

    @Test
    void naoDeveAdicionarProdutoDuplicado() {

        pedido.adicionarItem(new ItemPedido(produto, 10));

        assertThrows(
                IllegalStateException.class,
                () -> pedido.adicionarItem(new ItemPedido(produto, 5))
        );

        assertEquals(1, pedido.getItens().size());
    }

    @Test
    void deveRemoverItem() {

        ItemPedido item = new ItemPedido(produto, 10);

        pedido.adicionarItem(item);
        pedido.removerItem(item);

        assertTrue(pedido.getItens().isEmpty());
    }

    @Test
    void naoDeveFinalizarPedidoVazio() {

        assertThrows(
                IllegalStateException.class,
                pedido::finalizarPedido
        );
    }

    @Test
    void deveFinalizarPedido() {

        pedido.adicionarItem(new ItemPedido(produto, 10));
        pedido.finalizarPedido();

        assertEquals(
                StatusPedido.AGUARDANDO_PAGAMENTO,
                pedido.getStatus()
        );
    }

    @Test
    void naoDeveConfirmarPedidoPendente() {

        assertThrows(
                IllegalStateException.class,
                pedido::confirmarPagamento
        );
    }

    @Test
    void deveConfirmarPagamento() {

        pedido.adicionarItem(new ItemPedido(produto, 10));
        pedido.finalizarPedido();
        pedido.confirmarPagamento();

        assertEquals(StatusPedido.CONFIRMADO, pedido.getStatus());
    }

    @Test
    void naoDeveAlterarPedidoFinalizado() {

        ItemPedido item = new ItemPedido(produto, 10);

        pedido.adicionarItem(item);
        pedido.finalizarPedido();

        assertThrows(
                IllegalStateException.class,
                () -> pedido.removerItem(item)
        );
    }

    @Test
    void deveCancelarPedido() {

        pedido.cancelarPedido();

        assertEquals(StatusPedido.CANCELADO, pedido.getStatus());
    }

    @Test
    void deveIdentificarReservaExpirada() {

        assertFalse(
                pedido.reservaExpirada(
                        pedido.getDataCriacao().plusMinutes(14)
                )
        );

        assertTrue(
                pedido.reservaExpirada(
                        pedido.getDataCriacao().plusMinutes(15)
                )
        );
    }

    @Test
    void naoDeveExpirarPedidoConfirmado() {

        pedido.adicionarItem(new ItemPedido(produto, 10));
        pedido.finalizarPedido();
        pedido.confirmarPagamento();

        assertFalse(
                pedido.reservaExpirada(
                        pedido.getDataCriacao().plusHours(1)
                )
        );
    }
}