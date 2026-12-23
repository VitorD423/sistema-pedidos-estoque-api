package br.com.vitordiego.pedidos.cliente;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClienteResponse cadastrar(
            @RequestBody ClienteRequest request) {

        return clienteService.cadastrar(request);
    }

    @GetMapping
    public List<ClienteResponse> listar() {

        return clienteService.listar();
    }

    @GetMapping("/{id}")
    public ClienteResponse buscarPorId(
            @PathVariable Long id) {

        return clienteService.consultarPorId(id);
    }

    @GetMapping("/nome")
    public List<ClienteResponse> buscarPorNome(
            @RequestParam String nome) {

        return clienteService.consultarPorNome(nome);
    }

    @PostMapping("/{id}/enderecos")
    @ResponseStatus(HttpStatus.CREATED)
    public ClienteResponse adicionarEndereco(
            @PathVariable Long id,
            @RequestBody EnderecoRequest request) {

        return clienteService.adicionarEndereco(id, request);
    }

    @PutMapping("/{id}/dados")
    public ClienteResponse atualizarDados(
            @PathVariable Long id,
            @RequestBody ClienteAtualizacaoRequest request) {

        return clienteService.atualizarDados(id, request);
    }

    @DeleteMapping("/{id}/enderecos/{indice}")
    public ClienteResponse removerEndereco(
            @PathVariable Long id,
            @PathVariable int indice) {

        return clienteService.removerEndereco(id, indice);
    }
}