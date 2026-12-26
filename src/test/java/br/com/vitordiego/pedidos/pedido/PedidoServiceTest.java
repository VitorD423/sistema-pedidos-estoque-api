package br.com.vitordiego.pedidos.pedido;

import br.com.vitordiego.pedidos.cliente.Cliente;
import br.com.vitordiego.pedidos.cliente.ClienteService;
import br.com.vitordiego.pedidos.estoque.Estoque;
import br.com.vitordiego.pedidos.estoque.EstoqueService;
import br.com.vitordiego.pedidos.produto.Produto;
import br.com.vitordiego.pedidos.excecao.RecursoNaoEncontradoException;

import org.springframework.context.ApplicationEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PedidoServiceTest {

    private PedidoRepository pedidoRepository;
    private EstoqueService estoqueService;
    private ClienteService clienteService;
    private ApplicationEventPublisher eventos;

    private PedidoService pedidoService;
    private Pedido pedido;
    private Produto produto;

    @BeforeEach
    void preparar() {

        pedidoRepository = mock(PedidoRepository.class);
        estoqueService = mock(EstoqueService.class);
        clienteService = mock(ClienteService.class);
        eventos = mock(ApplicationEventPublisher.class);

        pedidoService = new PedidoService(
                pedidoRepository,
                estoqueService,
                clienteService,
                eventos
        );

        Cliente cliente = new Cliente(
                "Cliente Teste",
                "52998224725",
                "cliente@example.com",
                "81900000000"
        );

        pedido = spy(new Pedido(cliente));

        doReturn(1L).when(pedido).getId();

        produto = mock(Produto.class);

        when(produto.getId()).thenReturn(1L);
        when(produto.isAtivo()).thenReturn(true);
        when(produto.getPreco())
                .thenReturn(new BigDecimal("7.99"));

        Estoque estoque = mock(Estoque.class);

        when(estoque.getProduto()).thenReturn(produto);

        when(estoqueService.buscarPorId(1L))
                .thenReturn(estoque);

        when(pedidoRepository.buscarParaAtualizar(1L))
                .thenReturn(Optional.of(pedido));
    }

    @Test
    void deveReservarEstoqueAoAdicionarItem() {

        pedidoService.adicionarItem(1L, 1L, 10);

        verify(estoqueService).reservar(1L, 10);

        assertEquals(1, pedido.getItens().size());
    }

    @Test
    void naoDeveAdicionarItemComEstoqueInsuficiente() {

        doThrow(new IllegalStateException(
                "Estoque disponível insuficiente"
        )).when(estoqueService).reservar(1L, 100);

        assertThrows(
                IllegalStateException.class,
                () -> pedidoService.adicionarItem(1L, 1L, 100)
        );

        assertTrue(pedido.getItens().isEmpty());
    }

    @Test
    void deveReservarDiferencaAoAumentarQuantidade() {

        pedido.adicionarItem(new ItemPedido(produto, 10));

        pedidoService.alterarQuantidade(1L, 1L, 30);

        verify(estoqueService).reservar(1L, 20);

        assertEquals(30, pedido.getItens().get(0).getQuantidade());
    }

    @Test
    void deveLiberarDiferencaAoDiminuirQuantidade() {

        pedido.adicionarItem(new ItemPedido(produto, 30));

        pedidoService.alterarQuantidade(1L, 1L, 10);

        verify(estoqueService).liberarReserva(1L, 20);

        assertEquals(10, pedido.getItens().get(0).getQuantidade());
    }

    @Test
    void deveBaixarEstoqueAoConfirmarPagamento() {

        pedido.adicionarItem(new ItemPedido(produto, 10));
        pedido.finalizarPedido();

        pedidoService.confirmarPagamento(1L);

        verify(estoqueService).baixarEstoque(1L, 10);

        assertEquals(StatusPedido.CONFIRMADO, pedido.getStatus());
    }

    @Test
    void deveLiberarReservaAoCancelarPedido() {

        pedido.adicionarItem(new ItemPedido(produto, 10));

        pedidoService.cancelarPedido(1L);

        verify(estoqueService).liberarReserva(1L, 10);

        verify(eventos).publishEvent(
                new PedidoCanceladoEvent(1L)
        );

        assertEquals(StatusPedido.CANCELADO, pedido.getStatus());
    }

    @Test
    void deveLancarExcecaoQuandoPedidoNaoExiste() {

        when(pedidoRepository.buscarParaAtualizar(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                RecursoNaoEncontradoException.class,
                () -> pedidoService.buscarPorId(999L)
        );
    }
}