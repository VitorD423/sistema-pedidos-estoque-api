package br.com.vitordiego.pedidos.relatorio;

import br.com.vitordiego.pedidos.estoque.EstoqueResponse;
import br.com.vitordiego.pedidos.pedido.StatusPedido;

import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/relatorios")
public class RelatorioController {

    private final RelatorioService relatorioService;

    public RelatorioController(
            RelatorioService relatorioService) {

        this.relatorioService = relatorioService;
    }

    @GetMapping("/vendas/total")
    public BigDecimal totalVendas() {

        return relatorioService
                .calcularTotalVendasConfirmadas();
    }

    @GetMapping("/pedidos/status")
    public Map<StatusPedido, Long> pedidosPorStatus() {

        return relatorioService.contarPedidosPorStatus();
    }

    @GetMapping("/vendas/sku")
    public Map<String, Long> vendasPorSku() {

        return relatorioService.quantidadeVendidaPorSku();
    }

    @GetMapping("/estoques/reposicao")
    public List<EstoqueResponse> estoquesParaReposicao() {

        return relatorioService.listarReposicao();
    }
}