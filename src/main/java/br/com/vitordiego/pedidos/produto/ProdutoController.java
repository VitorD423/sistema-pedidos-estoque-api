package br.com.vitordiego.pedidos.produto;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoService service;

    public ProdutoController(ProdutoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProdutoResponse cadastrar(@RequestBody ProdutoRequest dados) {
        return service.cadastrar(dados);
    }

    @GetMapping
    public List<ProdutoResponse> listar() {
        return service.listar();
    }

    @GetMapping("/sku/{sku}")
    public ResponseEntity<ProdutoResponse> buscarPorSku(
            @PathVariable String sku) {
        return ResponseEntity.of(service.buscarPorSku(sku));
    }

    @PatchMapping("/{id}/preco")
    public ResponseEntity<ProdutoResponse> alterarPreco(
            @PathVariable Long id,
            @RequestBody AlteracaoPreco dados) {

        return ResponseEntity.of(
                service.alterarPreco(id, dados.preco()));
    }

    @PatchMapping("/{id}/ativar")
    public ResponseEntity<ProdutoResponse> ativar(
            @PathVariable Long id) {

        return ResponseEntity.of(service.ativar(id));
    }

    @PatchMapping("/{id}/desativar")
    public ResponseEntity<ProdutoResponse> desativar(
            @PathVariable Long id) {

        return ResponseEntity.of(service.desativar(id));
    }

    public record AlteracaoPreco(BigDecimal preco) {
    }
}