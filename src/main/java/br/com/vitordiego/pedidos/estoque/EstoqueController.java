package br.com.vitordiego.pedidos.estoque;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/estoques")
public class EstoqueController {

    private final EstoqueService service;

    public EstoqueController(EstoqueService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EstoqueResponse cadastrar(@RequestBody EstoqueRequest dados) {
        return service.cadastrar(dados);
    }

    @GetMapping
    public List<EstoqueResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{idProduto}")
    public EstoqueResponse buscarPorId(@PathVariable Long idProduto) {
        return service.consultarPorId(idProduto);
    }

    @GetMapping("/sku/{sku}")
    public EstoqueResponse buscarPorSku(@PathVariable String sku) {
        return service.consultarPorSku(sku);
    }

    @GetMapping("/reposicao")
    public List<EstoqueResponse> listarReposicao() {
        return service.listarReposicao();
    }

    @PatchMapping("/{idProduto}/entrada")
    public EstoqueResponse registrarEntrada(
            @PathVariable Long idProduto,
            @RequestBody MovimentacaoEstoque dados) {

        return service.registrarEntrada(
                idProduto, dados.quantidade());
    }

    public record MovimentacaoEstoque(int quantidade) {
    }
}