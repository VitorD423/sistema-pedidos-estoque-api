package br.com.vitordiego.pedidos.categoria;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;

@RestController
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaService service;

    public CategoriaController(CategoriaService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Categoria cadastrar(@RequestBody CadastroCategoria dados) {
        return service.cadastrar(dados.nome());
    }

    @GetMapping
    public List<Categoria> listar() {
        return service.listar();
    }

    public record CadastroCategoria(String nome) {
    }
}