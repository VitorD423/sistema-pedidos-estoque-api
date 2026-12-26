package br.com.vitordiego.pedidos.produto;

import br.com.vitordiego.pedidos.excecao.RecursoNaoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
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
    public ProdutoResponse cadastrar(
            @RequestBody ProdutoRequest dados) {

        return service.cadastrar(dados);
    }

    @GetMapping
    public List<ProdutoResponse> listar() {
        return service.listar();
    }

    @GetMapping("/sku/{sku}")
    public ProdutoResponse buscarPorSku(
            @PathVariable String sku) {

        return service.buscarPorSku(sku)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Produto não encontrado"));
    }

    @PatchMapping("/{id}/preco")
    public ProdutoResponse alterarPreco(
            @PathVariable Long id,
            @RequestBody AlteracaoPreco dados) {

        return service.alterarPreco(id, dados.preco())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Produto não encontrado"));
    }

    @PatchMapping("/{id}/ativar")
    public ProdutoResponse ativar(
            @PathVariable Long id) {

        return service.ativar(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Produto não encontrado"));
    }

    @PatchMapping("/{id}/desativar")
    public ProdutoResponse desativar(
            @PathVariable Long id) {

        return service.desativar(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Produto não encontrado"));
    }

    public record AlteracaoPreco(BigDecimal preco) {
    }
}