package br.com.vitordiego.pedidos.pedido;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse cadastrar(
            @RequestBody PedidoRequest request) {

        return pedidoService.cadastrar(request);
    }

    @GetMapping
    public List<PedidoResponse> listar() {

        return pedidoService.listar();
    }

    @GetMapping("/{id}")
    public PedidoResponse buscarPorId(
            @PathVariable Long id) {

        return pedidoService.consultarPorId(id);
    }

    @PostMapping("/{id}/itens")
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse adicionarItem(
            @PathVariable Long id,
            @RequestBody ItemPedidoRequest request) {

        return pedidoService.adicionarItem(id, request);
    }

    @DeleteMapping("/{id}/itens/{produtoId}")
    public PedidoResponse removerItem(
            @PathVariable Long id,
            @PathVariable Long produtoId) {

        return pedidoService.removerItemDoPedido(
                id, produtoId);
    }

    @PatchMapping("/{id}/itens/{produtoId}/quantidade")
    public PedidoResponse alterarQuantidade(
            @PathVariable Long id,
            @PathVariable Long produtoId,
            @RequestBody QuantidadeRequest request) {

        return pedidoService.alterarQuantidadeItem(
                id, produtoId, request.quantidade());
    }

    @PatchMapping("/{id}/finalizar")
    public PedidoResponse finalizar(
            @PathVariable Long id) {

        return pedidoService.finalizar(id);
    }

    @PatchMapping("/{id}/cancelar")
    public PedidoResponse cancelar(
            @PathVariable Long id) {

        return pedidoService.cancelar(id);
    }

    public record QuantidadeRequest(int quantidade) {
    }
}