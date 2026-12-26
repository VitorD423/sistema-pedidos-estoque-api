package br.com.vitordiego.pedidos.pedido;

import br.com.vitordiego.pedidos.categoria.*;
import br.com.vitordiego.pedidos.cliente.*;
import br.com.vitordiego.pedidos.estoque.*;
import br.com.vitordiego.pedidos.pagamento.*;
import br.com.vitordiego.pedidos.produto.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PedidoPagamentoIntegracaoTest {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private EstoqueService estoqueService;

    @Autowired
    private PedidoService pedidoService;

    @Autowired
    private PagamentoService pagamentoService;

    @Autowired
    private PagamentoRepository pagamentoRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager entityManager;

    private Long produtoId;
    private Long clienteId;

    @BeforeEach
    void prepararDados() {

        assertEquals(
                "PEDIDOS_TEST",
                jdbcTemplate.queryForObject(
                        "SELECT USER FROM dual",
                        String.class
                )
        );

        Categoria categoria = categoriaRepository.save(
                new Categoria("Alimentos")
        );

        Produto produto = produtoRepository.save(
                new Produto(
                        "Arroz",
                        "Tio João",
                        "1 kg",
                        new BigDecimal("7.99"),
                        TipoProduto.PERECIVEL,
                        categoria,
                        LocalDate.now().plusMonths(6)
                )
        );

        produtoId = produto.getId();

        Cliente cliente = clienteService.cadastrarCliente(
                new Cliente(
                        "Cliente Teste",
                        "52998224725",
                        "cliente@example.com",
                        "81900000000"
                )
        );

        clienteId = cliente.getId();

        estoqueService.cadastrarEstoque(
                produtoId, 100, 20, "A01"
        );
    }

    @Test
    void deveConfirmarVendaEBaixarEstoque() {

        Long pedidoId = criarPedido();

        Estoque estoque = estoqueService.buscarPorId(produtoId);

        assertEquals(100, estoque.getQuantidadeFisica());
        assertEquals(10, estoque.getQuantidadeReservada());

        Long pagamentoId = criarPagamento(pedidoId);

        pagamentoService.aprovarPagamento(pagamentoId);

        sincronizarBanco();

        estoque = estoqueService.buscarPorId(produtoId);

        assertEquals(90, estoque.getQuantidadeFisica());
        assertEquals(0, estoque.getQuantidadeReservada());

        assertEquals(
                StatusPedido.CONFIRMADO,
                pedidoService.buscarPorId(pedidoId).getStatus()
        );

        assertEquals(
                StatusPagamento.APROVADO,
                pagamentoRepository.findById(pagamentoId)
                        .orElseThrow().getStatus()
        );
    }

    @Test
    void deveCancelarPedidoEPagamento() {

        Long pedidoId = criarPedido();
        Long pagamentoId = criarPagamento(pedidoId);

        pedidoService.cancelarPedido(pedidoId);

        sincronizarBanco();

        Estoque estoque = estoqueService.buscarPorId(produtoId);

        assertEquals(100, estoque.getQuantidadeFisica());
        assertEquals(0, estoque.getQuantidadeReservada());

        assertEquals(
                StatusPedido.CANCELADO,
                pedidoService.buscarPorId(pedidoId).getStatus()
        );

        assertEquals(
                StatusPagamento.CANCELADO,
                pagamentoRepository.findById(pagamentoId)
                        .orElseThrow().getStatus()
        );
    }

    @Test
    void deveReembolsarEReporEstoque() {

        Long pedidoId = criarPedido();
        Long pagamentoId = criarPagamento(pedidoId);

        pagamentoService.aprovarPagamento(pagamentoId);
        pagamentoService.reembolsarPagamento(pagamentoId);

        sincronizarBanco();

        Estoque estoque = estoqueService.buscarPorId(produtoId);

        assertEquals(100, estoque.getQuantidadeFisica());
        assertEquals(0, estoque.getQuantidadeReservada());

        assertEquals(
                StatusPedido.CANCELADO,
                pedidoService.buscarPorId(pedidoId).getStatus()
        );

        assertEquals(
                StatusPagamento.REEMBOLSADO,
                pagamentoRepository.findById(pagamentoId)
                        .orElseThrow().getStatus()
        );
    }

    @Test
    void deveExpirarPedidoECancelarPagamento() {

        Long pedidoId = criarPedido();
        Long pagamentoId = criarPagamento(pedidoId);

        Pedido pedido = pedidoService.buscarPorId(pedidoId);

        pedidoService.expirarPedidos(
                pedido.getDataCriacao().plusMinutes(16)
        );

        sincronizarBanco();

        assertEquals(
                StatusPedido.CANCELADO,
                pedidoService.buscarPorId(pedidoId).getStatus()
        );

        assertEquals(
                StatusPagamento.CANCELADO,
                pagamentoRepository.findById(pagamentoId)
                        .orElseThrow().getStatus()
        );

        Estoque estoque = estoqueService.buscarPorId(produtoId);

        assertEquals(100, estoque.getQuantidadeDisponivel());
        assertEquals(0, estoque.getQuantidadeReservada());
    }

    private Long criarPedido() {

        Pedido pedido = pedidoService.criarPedido(clienteId);

        pedidoService.adicionarItem(
                pedido.getId(), produtoId, 10
        );

        pedidoService.finalizarPedido(pedido.getId());

        return pedido.getId();
    }

    private Long criarPagamento(Long pedidoId) {

        return pagamentoService.criarPagamento(
                pedidoId, FormaPagamento.PIX
        ).getId();
    }

    private void sincronizarBanco() {

        entityManager.flush();
        entityManager.clear();
    }
}