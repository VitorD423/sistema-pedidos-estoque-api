package br.com.vitordiego.pedidos.config;

import br.com.vitordiego.pedidos.usuario.UsuarioService;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfLogoutHandler;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sessao")
public class SessaoController {

    private final UsuarioService usuarioService;
    private final SessionRegistry sessionRegistry;

    public SessaoController(
            UsuarioService usuarioService,
            SessionRegistry sessionRegistry) {
        this.usuarioService = usuarioService;
        this.sessionRegistry = sessionRegistry;
    }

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

    @PatchMapping("/senha")
    public ResponseEntity<Void> alterarSenha(
            Authentication authentication,
            @RequestBody AlteracaoSenhaRequest dados,
            HttpServletRequest request,
            HttpServletResponse response) {

        usuarioService.alterarSenha(
                authentication.getName(),
                dados.senhaAtual(),
                dados.novaSenha(),
                dados.confirmacaoNovaSenha());

        // Expira as sessões do próprio usuário após a gravação da senha.
        sessionRegistry.getAllSessions(
                        authentication.getPrincipal(), false)
                .forEach(SessionInformation::expireNow);

        new CsrfLogoutHandler(CookieCsrfTokenRepository.withHttpOnlyFalse())
                .logout(request, response, authentication);
        new SecurityContextLogoutHandler()
                .logout(request, response, authentication);

        return ResponseEntity.noContent().build();
    }

    public record AlteracaoSenhaRequest(
            @Schema(accessMode = Schema.AccessMode.WRITE_ONLY, format = "password")
            String senhaAtual,
            @Schema(accessMode = Schema.AccessMode.WRITE_ONLY, format = "password")
            String novaSenha,
            @Schema(accessMode = Schema.AccessMode.WRITE_ONLY, format = "password")
            String confirmacaoNovaSenha
    ) {
        @Override
        public String toString() {
            return "AlteracaoSenhaRequest[campos protegidos]";
        }
    }

    public record SessaoResponse(
            String login,
            String perfil
    ) {
    }
}
