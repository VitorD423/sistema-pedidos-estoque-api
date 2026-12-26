package br.com.vitordiego.pedidos.pagamento;

import br.com.vitordiego.pedidos.pedido.Pedido;
import br.com.vitordiego.pedidos.pedido.PedidoService;
import br.com.vitordiego.pedidos.pedido.StatusPedido;
import br.com.vitordiego.pedidos.pedido.PedidoCanceladoEvent;
import br.com.vitordiego.pedidos.excecao.RecursoNaoEncontradoException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PagamentoServiceTest {

    private PagamentoRepository pagamentoRepository;
    private PedidoService pedidoService;
    private PagamentoService pagamentoService;

    private Pedido pedido;
    private Pagamento pagamento;

    @BeforeEach
    void preparar() {

        pagamentoRepository = mock(PagamentoRepository.class);
        pedidoService = mock(PedidoService.class);

        pagamentoService = new PagamentoService(
                pagamentoRepository,
                pedidoService
        );

        pedido = mock(Pedido.class);

        when(pedido.getId()).thenReturn(1L);

        when(pedido.getStatus())
                .thenReturn(StatusPedido.AGUARDANDO_PAGAMENTO);

        when(pedido.calcularTotal())
                .thenReturn(new BigDecimal("79.90"));

        pagamento = new Pagamento(pedido, FormaPagamento.PIX);

        when(pedidoService.buscarParaPagamento(1L))
                .thenReturn(pedido);

        when(pedidoService.buscarPorId(1L))
                .thenReturn(pedido);

        when(pagamentoRepository.buscarIdPedido(1L))
                .thenReturn(Optional.of(1L));

        when(pagamentoRepository.findById(1L))
                .thenReturn(Optional.of(pagamento));
    }

    @Test
    void deveCriarPagamento() {

        when(pagamentoRepository.save(any(Pagamento.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Pagamento resultado = pagamentoService.criarPagamento(
                1L, FormaPagamento.PIX
        );

        assertEquals(StatusPagamento.PENDENTE, resultado.getStatus());
        assertEquals(new BigDecimal("79.90"), resultado.getValor());

        verify(pagamentoRepository).save(any(Pagamento.class));
    }

    @Test
    void naoDeveCriarPagamentoDuplicado() {

        when(pagamentoRepository.existsByPedido_IdAndStatusIn(
                1L,
                List.of(
                        StatusPagamento.PENDENTE,
                        StatusPagamento.APROVADO
                )
        )).thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> pagamentoService.criarPagamento(
                        1L, FormaPagamento.PIX
                )
        );

        verify(pagamentoRepository, never())
                .save(any(Pagamento.class));
    }

    @Test
    void deveConfirmarPedidoAoAprovarPagamento() {

        pagamentoService.aprovarPagamento(1L);

        verify(pedidoService).confirmarPagamento(1L);

        assertEquals(StatusPagamento.APROVADO, pagamento.getStatus());
    }

    @Test
    void naoDeveAprovarSeConfirmacaoDoPedidoFalhar() {

        doThrow(new IllegalStateException("Estoque insuficiente"))
                .when(pedidoService).confirmarPagamento(1L);

        assertThrows(
                IllegalStateException.class,
                () -> pagamentoService.aprovarPagamento(1L)
        );

        assertEquals(StatusPagamento.PENDENTE, pagamento.getStatus());
    }

    @Test
    void deveRecusarPagamentoSemConfirmarPedido() {

        pagamentoService.recusarPagamento(1L);

        verify(pedidoService, never()).confirmarPagamento(1L);

        assertEquals(StatusPagamento.RECUSADO, pagamento.getStatus());
    }

    @Test
    void deveCancelarPedidoAoReembolsarPagamento() {

        pagamento.aprovar();

        when(pedido.getStatus())
                .thenReturn(StatusPedido.CONFIRMADO);

        pagamentoService.reembolsarPagamento(1L);

        verify(pedidoService).cancelarPedidoPorReembolso(1L);

        assertEquals(StatusPagamento.REEMBOLSADO, pagamento.getStatus());
    }

    @Test
    void deveCancelarPagamentoAoReceberEvento() {

        when(pagamentoRepository.findAllByPedido_IdAndStatus(
                1L,
                StatusPagamento.PENDENTE
        )).thenReturn(List.of(pagamento));

        pagamentoService.aoCancelarPedido(
                new PedidoCanceladoEvent(1L)
        );

        assertEquals(StatusPagamento.CANCELADO, pagamento.getStatus());
    }

    @Test
    void deveLancarExcecaoQuandoPagamentoNaoExiste() {

        when(pagamentoRepository.buscarIdPedido(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                RecursoNaoEncontradoException.class,
                () -> pagamentoService.buscarPorId(999L)
        );
    }
}