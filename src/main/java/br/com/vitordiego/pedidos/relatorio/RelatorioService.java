package br.com.vitordiego.pedidos.relatorio;

import br.com.vitordiego.pedidos.estoque.Estoque;
import br.com.vitordiego.pedidos.estoque.EstoqueService;
import br.com.vitordiego.pedidos.pedido.ItemPedido;
import br.com.vitordiego.pedidos.pedido.Pedido;
import br.com.vitordiego.pedidos.pedido.PedidoService;
import br.com.vitordiego.pedidos.pedido.StatusPedido;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class RelatorioService {

    private final PedidoService pedidoService;
    private final EstoqueService estoqueService;

    public RelatorioService(PedidoService pedidoService,
                            EstoqueService estoqueService) {

        if (pedidoService == null || estoqueService == null) {
            throw new IllegalArgumentException(
                    "Os serviços são obrigatórios");
        }

        this.pedidoService = pedidoService;
        this.estoqueService = estoqueService;
    }

    public BigDecimal calcularTotalVendasConfirmadas() {
        return pedidoService.listarPedidos()
                .stream()
                .filter(pedido -> pedido.getStatus() == StatusPedido.CONFIRMADO)
                .map(Pedido::calcularTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<StatusPedido, Long> contarPedidosPorStatus() {
        return pedidoService.listarPedidos()
                .stream()
                .collect(Collectors.groupingBy(
                        Pedido::getStatus,
                        Collectors.counting()
                ));
    }

    public Map<String, Long> quantidadeVendidaPorSku() {
        return pedidoService.listarPedidos()
                .stream()
                .filter(pedido -> pedido.getStatus() == StatusPedido.CONFIRMADO)
                .flatMap(pedido -> pedido.getItens().stream())
                .collect(Collectors.groupingBy(
                        item -> item.getProduto().getSku(),
                        Collectors.summingLong(ItemPedido::getQuantidade)
                ));
    }

    public List<Estoque> listarEstoquesParaReposicao() {
        return estoqueService.listarEstoquesParaReposicao();
    }
}