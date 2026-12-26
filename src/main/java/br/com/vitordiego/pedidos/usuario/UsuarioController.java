package br.com.vitordiego.pedidos.usuario;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse cadastrar(
            @RequestBody UsuarioRequest request) {

        Usuario usuario = usuarioService.cadastrar(
                request.login(),
                request.senha(),
                PerfilUsuario.OPERADOR
        );

        return UsuarioResponse.de(usuario);
    }
}