package br.com.vitordiego.pedidos.pedido;

import br.com.vitordiego.pedidos.categoria.Categoria;
import br.com.vitordiego.pedidos.cliente.Cliente;
import br.com.vitordiego.pedidos.cliente.ClienteService;
import br.com.vitordiego.pedidos.estoque.Estoque;
import br.com.vitordiego.pedidos.estoque.EstoqueService;
import br.com.vitordiego.pedidos.produto.Produto;
import br.com.vitordiego.pedidos.produto.TipoProduto;
import br.com.vitordiego.pedidos.pagamento.Pagamento;
import br.com.vitordiego.pedidos.pagamento.PagamentoService;
import br.com.vitordiego.pedidos.pagamento.FormaPagamento;
import java.math.BigDecimal;
import java.time.LocalDate;

public class PedidoServiceTest {

    public static void main(String[] args) {

        ClienteService clienteService = new ClienteService();
        EstoqueService estoqueService = new EstoqueService();

        PedidoService pedidoService = new PedidoService(
                estoqueService, clienteService
        );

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

        System.out.println("ADICIONANDO 20 UNIDADES");

        pedidoService.adicionarItem(
                pedido.getId(), arroz.getId(), 20);

        exibirEstoque(estoque);

        System.out.println("\nALTERANDO PARA 30 UNIDADES");

        pedidoService.alterarQuantidade(
                pedido.getId(), arroz.getId(), 30);

        exibirEstoque(estoque);

        System.out.println("\nALTERANDO PARA 15 UNIDADES");

        pedidoService.alterarQuantidade(
                pedido.getId(), arroz.getId(), 15);

        exibirEstoque(estoque);

        System.out.println("\nFINALIZANDO PEDIDO");

        pedidoService.finalizarPedido(pedido.getId());
        System.out.println(pedido.getStatus());

        System.out.println("\nCONFIRMANDO PAGAMENTO");

        pedidoService.confirmarPagamento(pedido.getId());

        System.out.println(pedido.getStatus());
        System.out.println("Total: R$ " + pedido.calcularTotal());

        exibirEstoque(estoque);

        System.out.println("\nCANCELANDO PEDIDO");

        pedidoService.cancelarPedido(pedido.getId());

        System.out.println(pedido.getStatus());

        exibirEstoque(estoque);

        System.out.println("\nTESTE COM DOIS PEDIDOS");

        Pedido pedidoA = pedidoService.criarPedido(cliente.getId());
        Pedido pedidoB = pedidoService.criarPedido(cliente.getId());

        pedidoService.adicionarItem(
                pedidoA.getId(), arroz.getId(), 60);

        pedidoService.adicionarItem(
                pedidoB.getId(), arroz.getId(), 30);

        exibirEstoque(estoque);

        System.out.println("\nTESTE DE ESTOQUE INSUFICIENTE");

        try {
            pedidoService.alterarQuantidade(
                    pedidoB.getId(), arroz.getId(), 50);
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }

        exibirEstoque(estoque);

        System.out.println("\nTESTE DE ITEM DUPLICADO");

        try {
            pedidoService.adicionarItem(
                    pedidoA.getId(), arroz.getId(), 5);
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }

        exibirEstoque(estoque);

        System.out.println("\nREMOVENDO ITEM DO PEDIDO A");

        pedidoService.removerItem(pedidoA.getId(), arroz.getId());

        exibirEstoque(estoque);

        System.out.println("\nCANCELANDO PEDIDO B");

        pedidoService.cancelarPedido(pedidoB.getId());

        exibirEstoque(estoque);

        System.out.println("\nTESTE DE EXPIRAÇÃO");

        Pedido pedidoPendente = pedidoService.criarPedido(cliente.getId());
        Pedido pedidoAguardando = pedidoService.criarPedido(cliente.getId());
        Pedido pedidoConfirmado = pedidoService.criarPedido(cliente.getId());

        pedidoService.adicionarItem(
                pedidoPendente.getId(), arroz.getId(), 20);

        pedidoService.adicionarItem(
                pedidoAguardando.getId(), arroz.getId(), 15);

        pedidoService.adicionarItem(
                pedidoConfirmado.getId(), arroz.getId(), 10);

        pedidoService.finalizarPedido(pedidoAguardando.getId());

        pedidoService.finalizarPedido(pedidoConfirmado.getId());
        pedidoService.confirmarPagamento(pedidoConfirmado.getId());

        System.out.println("\nANTES DA EXPIRAÇÃO");

        exibirEstoque(estoque);

        pedidoService.expirarPedidos(
                pedidoPendente.getDataExpiracao().minusSeconds(1)
        );

        System.out.println("\nRESERVAS AINDA VÁLIDAS");

        exibirEstoque(estoque);

        pedidoService.expirarPedidos(
                pedidoConfirmado.getDataExpiracao().plusMinutes(1)
        );

        System.out.println("\nTESTE DE PAGAMENTO EXPIRADO");

        PagamentoService pagamentoService =
                new PagamentoService(pedidoService);

        Pedido pedidoExpiravel =
                pedidoService.criarPedido(cliente.getId());

        pedidoService.adicionarItem(
                pedidoExpiravel.getId(), arroz.getId(), 5);

        pedidoService.finalizarPedido(pedidoExpiravel.getId());

        Pagamento pagamentoExpiravel = pagamentoService.criarPagamento(
                pedidoExpiravel.getId(), FormaPagamento.PIX);

        pedidoService.expirarPedidos(
                pedidoExpiravel.getDataExpiracao().plusMinutes(1));

        System.out.println("Pedido: " + pedidoExpiravel.getStatus());

        System.out.println("Pagamento: " + pagamentoService
                .buscarPorId(pagamentoExpiravel.getId()).getStatus());

        try {
            pagamentoService.aprovarPagamento(pagamentoExpiravel.getId());
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }

        exibirEstoque(estoque);
    }


    private static void exibirEstoque(Estoque estoque) {
        System.out.println("Físico: " + estoque.getQuantidadeFisica());
        System.out.println("Reservado: " + estoque.getQuantidadeReservada());
        System.out.println("Disponível: " + estoque.getQuantidadeDisponivel());
    }

}




