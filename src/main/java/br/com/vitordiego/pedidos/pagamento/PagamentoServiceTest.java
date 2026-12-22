package br.com.vitordiego.pedidos.pagamento;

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

public class PagamentoServiceTest {

    public static void main(String[] args) {

        ClienteService clienteService = new ClienteService();
        EstoqueService estoqueService = new EstoqueService();

        PedidoService pedidoService = new PedidoService(
                estoqueService, clienteService);

        PagamentoService pagamentoService =
                new PagamentoService(pedidoService);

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

        Estoque estoque = new Estoque(arroz, 100, 20, "A01");

        estoqueService.cadastrarEstoque(estoque);

        Pedido pedido = pedidoService.criarPedido(cliente.getId());

        pedidoService.adicionarItem(
                pedido.getId(), arroz.getId(), 10);

        pedidoService.finalizarPedido(pedido.getId());

        System.out.println("CRIANDO PAGAMENTO");

        Pagamento pagamento = pagamentoService.criarPagamento(
                pedido.getId(), FormaPagamento.CARTAO_CREDITO);

        System.out.println("Valor: R$ " + pagamento.getValor());
        System.out.println("Status: " + pagamento.getStatus());

        System.out.println("\nTESTE DE PAGAMENTO DUPLICADO");

        try {
            pagamentoService.criarPagamento(
                    pedido.getId(), FormaPagamento.PIX);
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("\nRECUSANDO PAGAMENTO");

        pagamentoService.recusarPagamento(pagamento.getId());

        exibirEstado(pedido, pagamento, estoque);

        System.out.println("\nNOVA TENTATIVA VIA PIX");

        Pagamento novoPagamento = pagamentoService.criarPagamento(
                pedido.getId(), FormaPagamento.PIX);

        pagamentoService.aprovarPagamento(novoPagamento.getId());

        exibirEstado(pedido, novoPagamento, estoque);

        System.out.println("\nREEMBOLSANDO PAGAMENTO");

        pagamentoService.reembolsarPagamento(novoPagamento.getId());

        exibirEstado(pedido, novoPagamento, estoque);
    }

    private static void exibirEstado(Pedido pedido,
                                     Pagamento pagamento,
                                     Estoque estoque) {

        System.out.println("Pedido: " + pedido.getStatus());
        System.out.println("Pagamento: " + pagamento.getStatus());
        System.out.println("Físico: " + estoque.getQuantidadeFisica());
        System.out.println("Reservado: " + estoque.getQuantidadeReservada());
        System.out.println("Disponível: " + estoque.getQuantidadeDisponivel());
    }

}