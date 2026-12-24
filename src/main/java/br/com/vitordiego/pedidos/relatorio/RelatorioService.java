package br.com.vitordiego.pedidos.relatorio;

import br.com.vitordiego.pedidos.estoque.Estoque;
import br.com.vitordiego.pedidos.estoque.EstoqueResponse;
import br.com.vitordiego.pedidos.estoque.EstoqueService;
import br.com.vitordiego.pedidos.pedido.PedidoRepository;
import br.com.vitordiego.pedidos.pedido.StatusPedido;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class RelatorioService {

    private final PedidoRepository pedidoRepository;
    private final EstoqueService estoqueService;

    public RelatorioService(
            PedidoRepository pedidoRepository,
            EstoqueService estoqueService) {

        this.pedidoRepository = pedidoRepository;
        this.estoqueService = estoqueService;
    }

    public BigDecimal calcularTotalVendasConfirmadas() {

        BigDecimal total = pedidoRepository.somarTotalVendas(
                StatusPedido.CONFIRMADO);

        return total == null ? BigDecimal.ZERO : total;
    }

    public Map<StatusPedido, Long> contarPedidosPorStatus() {

        Map<StatusPedido, Long> resultado =
                new EnumMap<>(StatusPedido.class);

        for (StatusPedido status : StatusPedido.values()) {
            resultado.put(status, 0L);
        }

        for (PedidoRepository.ContagemStatus contagem :
                pedidoRepository.contarPorStatus()) {

            resultado.put(
                    contagem.getStatus(),
                    contagem.getQuantidade()
            );
        }

        return resultado;
    }

    public Map<String, Long> quantidadeVendidaPorSku() {

        Map<String, Long> resultado = new LinkedHashMap<>();

        for (PedidoRepository.VendaSku venda :
                pedidoRepository.somarQuantidadePorSku(
                        StatusPedido.CONFIRMADO)) {

            resultado.put(
                    venda.getSku(),
                    venda.getQuantidade()
            );
        }

        return resultado;
    }

    public List<Estoque> listarEstoquesParaReposicao() {

        return estoqueService.listarEstoquesParaReposicao();
    }

    public List<EstoqueResponse> listarReposicao() {

        return listarEstoquesParaReposicao()
                .stream()
                .map(EstoqueResponse::de)
                .toList();
    }
}