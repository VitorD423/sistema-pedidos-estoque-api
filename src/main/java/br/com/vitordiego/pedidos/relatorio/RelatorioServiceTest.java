package br.com.vitordiego.pedidos.relatorio;

import br.com.vitordiego.pedidos.categoria.Categoria;
import br.com.vitordiego.pedidos.cliente.Cliente;
import br.com.vitordiego.pedidos.cliente.ClienteService;
import br.com.vitordiego.pedidos.estoque.Estoque;
import br.com.vitordiego.pedidos.estoque.EstoqueService;
import br.com.vitordiego.pedidos.pedido.Pedido;
import br.com.vitordiego.pedidos.pedido.PedidoService;
import br.com.vitordiego.pedidos.produto.Produto;
import br.com.vitordiego.pedidos.produto.TipoProduto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class RelatorioServiceTest {

    public static void main(String[] args) {

        ClienteService clienteService = new ClienteService();
        EstoqueService estoqueService = new EstoqueService();

        PedidoService pedidoService = new PedidoService(
                estoqueService, clienteService);

        RelatorioService relatorioService = new RelatorioService(
                pedidoService, estoqueService);

        Cliente cliente = new Cliente(
                "João Silva",
                "529.982.247-25",
                "joao@example.com",
                "81999999999"
        );

        clienteService.cadastrarCliente(cliente);

        Categoria alimentos = new Categoria("Alimentos");

        Produto arroz = new Produto(
                "Arroz", "Tio João", "1 kg",
                new BigDecimal("6.99"),
                TipoProduto.PERECIVEL,
                alimentos,
                LocalDate.now().plusMonths(6)
        );

        Produto feijao = new Produto(
                "Feijão", "Camil", "1 kg",
                new BigDecimal("8.99"),
                TipoProduto.PERECIVEL,
                alimentos,
                LocalDate.now().plusMonths(6)
        );

        estoqueService.cadastrarEstoque(
                new Estoque(arroz, 100, 20, "A01"));

        estoqueService.cadastrarEstoque(
                new Estoque(feijao, 10, 5, "A02"));

        // Primeiro pedido confirmado

        Pedido pedido1 = pedidoService.criarPedido(cliente.getId());

        pedidoService.adicionarItem(pedido1.getId(), arroz.getId(), 10);
        pedidoService.adicionarItem(pedido1.getId(), feijao.getId(), 4);

        pedidoService.finalizarPedido(pedido1.getId());
        pedidoService.confirmarPagamento(pedido1.getId());

        // Segundo pedido confirmado

        Pedido pedido2 = pedidoService.criarPedido(cliente.getId());

        pedidoService.adicionarItem(pedido2.getId(), arroz.getId(), 5);

        pedidoService.finalizarPedido(pedido2.getId());
        pedidoService.confirmarPagamento(pedido2.getId());

        // Pedido cancelado

        Pedido pedido3 = pedidoService.criarPedido(cliente.getId());

        pedidoService.adicionarItem(pedido3.getId(), arroz.getId(), 3);

        pedidoService.cancelarPedido(pedido3.getId());

        // Pedido pendente

        Pedido pedido4 = pedidoService.criarPedido(cliente.getId());

        pedidoService.adicionarItem(pedido4.getId(), feijao.getId(), 2);

        // Relatórios

        System.out.println("TOTAL DE VENDAS CONFIRMADAS");

        System.out.println("R$ " +
                relatorioService.calcularTotalVendasConfirmadas());

        System.out.println("\nPEDIDOS POR STATUS");

        relatorioService.contarPedidosPorStatus()
                .forEach((status, quantidade) ->
                        System.out.println(status + ": " + quantidade));

        System.out.println("\nQUANTIDADE VENDIDA POR SKU");

        relatorioService.quantidadeVendidaPorSku()
                .forEach((sku, quantidade) ->
                        System.out.println(sku + ": " + quantidade));

        System.out.println("\nESTOQUES PARA REPOSIÇÃO");

        relatorioService.listarEstoquesParaReposicao()
                .forEach(estoque ->
                        System.out.println(
                                estoque.getProduto().getNome()
                                        + " - Disponível: "
                                        + estoque.getQuantidadeDisponivel()
                        ));
    }
}