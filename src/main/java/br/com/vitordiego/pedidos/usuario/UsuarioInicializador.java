package br.com.vitordiego.pedidos.usuario;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
public class UsuarioInicializador implements ApplicationRunner {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;

    @Value("${APP_ADMIN_PASSWORD:}")
    private String senhaAdmin;

    public UsuarioInicializador(
            UsuarioRepository usuarioRepository,
            UsuarioService usuarioService) {

        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
    }

    @Override
    public void run(ApplicationArguments args) {

        if (usuarioRepository.existsByLogin("admin")) {
            return;
        }

        if (senhaAdmin == null || senhaAdmin.isBlank()) {
            return;
        }

        usuarioService.cadastrar(
                "admin",
                senhaAdmin,
                PerfilUsuario.ADMIN
        );
    }
}