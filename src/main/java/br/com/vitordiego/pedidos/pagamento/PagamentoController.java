package br.com.vitordiego.pedidos.pagamento;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pagamentos")
public class PagamentoController {

    private final PagamentoService pagamentoService;

    public PagamentoController(
            PagamentoService pagamentoService) {

        this.pagamentoService = pagamentoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PagamentoResponse cadastrar(
            @RequestBody PagamentoRequest request) {

        return pagamentoService.cadastrar(request);
    }

    @GetMapping("/{id}")
    public PagamentoResponse buscarPorId(
            @PathVariable Long id) {

        return pagamentoService.consultarPorId(id);
    }

    @GetMapping("/pedido/{idPedido}")
    public List<PagamentoResponse> listarPorPedido(
            @PathVariable Long idPedido) {

        return pagamentoService.listarPorPedido(idPedido);
    }

    @PatchMapping("/{id}/aprovar")
    public PagamentoResponse aprovar(
            @PathVariable Long id) {

        return pagamentoService.aprovar(id);
    }

    @PatchMapping("/{id}/recusar")
    public PagamentoResponse recusar(
            @PathVariable Long id) {

        return pagamentoService.recusar(id);
    }

    @PatchMapping("/{id}/reembolsar")
    public PagamentoResponse reembolsar(
            @PathVariable Long id) {

        return pagamentoService.reembolsar(id);
    }
}