package br.com.vitordiego.pedidos.pagamento;

import br.com.vitordiego.pedidos.pedido.Pedido;
import br.com.vitordiego.pedidos.pedido.StatusPedido;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PagamentoTest {

    private Pedido pedido;
    private Pagamento pagamento;

    @BeforeEach
    void prepararPagamento() {

        pedido = mock(Pedido.class);

        when(pedido.getId()).thenReturn(1L);

        when(pedido.getStatus())
                .thenReturn(StatusPedido.AGUARDANDO_PAGAMENTO);

        when(pedido.calcularTotal())
                .thenReturn(new BigDecimal("79.90"));

        pagamento = new Pagamento(pedido, FormaPagamento.PIX);
    }

    @Test
    void deveCriarPagamentoPendente() {

        assertEquals(StatusPagamento.PENDENTE, pagamento.getStatus());
        assertEquals(FormaPagamento.PIX, pagamento.getFormaPagamento());
        assertEquals(new BigDecimal("79.90"), pagamento.getValor());
    }

    @Test
    void naoDeveCriarPagamentoSemPedido() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Pagamento(null, FormaPagamento.PIX)
        );
    }

    @Test
    void naoDeveCriarPagamentoParaPedidoPendente() {

        when(pedido.getStatus())
                .thenReturn(StatusPedido.PENDENTE);

        assertThrows(
                IllegalStateException.class,
                () -> new Pagamento(pedido, FormaPagamento.PIX)
        );
    }

    @Test
    void naoDeveAceitarFormaPagamentoNula() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Pagamento(pedido, null)
        );
    }

    @Test
    void naoDeveAceitarValorZero() {

        when(pedido.calcularTotal())
                .thenReturn(BigDecimal.ZERO);

        assertThrows(
                IllegalStateException.class,
                () -> new Pagamento(pedido, FormaPagamento.PIX)
        );
    }

    @Test
    void deveAprovarPagamento() {

        pagamento.aprovar();

        assertEquals(StatusPagamento.APROVADO, pagamento.getStatus());
    }

    @Test
    void deveRecusarPagamento() {

        pagamento.recusar();

        assertEquals(StatusPagamento.RECUSADO, pagamento.getStatus());
    }

    @Test
    void deveCancelarPagamento() {

        pagamento.cancelar();

        assertEquals(StatusPagamento.CANCELADO, pagamento.getStatus());
    }

    @Test
    void deveReembolsarPagamentoAprovado() {

        pagamento.aprovar();
        pagamento.reembolsar();

        assertEquals(StatusPagamento.REEMBOLSADO, pagamento.getStatus());
    }

    @Test
    void naoDeveReembolsarPagamentoPendente() {

        assertThrows(
                IllegalStateException.class,
                pagamento::reembolsar
        );
    }

    @Test
    void naoDeveAprovarPagamentoRecusado() {

        pagamento.recusar();

        assertThrows(
                IllegalStateException.class,
                pagamento::aprovar
        );
    }

    @Test
    void naoDeveAprovarPagamentoDuasVezes() {

        pagamento.aprovar();

        assertThrows(
                IllegalStateException.class,
                pagamento::aprovar
        );
    }
}