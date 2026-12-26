package br.com.vitordiego.pedidos.config;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sessao")
public class SessaoController {

    @GetMapping("/csrf")
    public ResponseEntity<Void> csrf(CsrfToken csrfToken) {

        csrfToken.getToken();

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/usuario")
    public SessaoResponse usuario(Authentication authentication) {

        boolean administrador = authentication
                .getAuthorities()
                .stream()
                .anyMatch(autoridade ->
                        autoridade.getAuthority().equals("ROLE_ADMIN"));

        return new SessaoResponse(
                authentication.getName(),
                administrador ? "ADMIN" : "OPERADOR"
        );
    }

    public record SessaoResponse(
            String login,
            String perfil
    ) {
    }
}