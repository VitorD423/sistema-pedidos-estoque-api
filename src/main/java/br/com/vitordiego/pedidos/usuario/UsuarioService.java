package br.com.vitordiego.pedidos.usuario;

import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

@Service
@Transactional
public class UsuarioService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario cadastrar(
            String login,
            String senha,
            PerfilUsuario perfil) {

        String loginNormalizado = Usuario.normalizarLogin(login);

        validarNovaSenha(senha);

        if (usuarioRepository.existsByLogin(loginNormalizado)) {
            throw new IllegalStateException(
                    "Login já cadastrado");
        }

        String senhaHash = passwordEncoder.encode(senha);

        Usuario usuario = new Usuario(
                loginNormalizado,
                senhaHash,
                perfil
        );

        return usuarioRepository.save(usuario);
    }

    public void alterarSenha(
            String login,
            String senhaAtual,
            String novaSenha,
            String confirmacaoNovaSenha) {

        validarNovaSenha(novaSenha);

        if (!novaSenha.equals(confirmacaoNovaSenha)) {
            throw new IllegalArgumentException(
                    "A confirmação da nova senha não confere");
        }

        String loginNormalizado = Usuario.normalizarLogin(login);

        Usuario usuario = usuarioRepository
                .buscarParaAlterarSenha(loginNormalizado)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Não foi possível alterar a senha"));

        if (!usuario.isAtivo()
                || senhaAtual == null
                || senhaAtual.isEmpty()
                || senhaAtual.getBytes(StandardCharsets.UTF_8).length > 72
                || !passwordEncoder.matches(
                        senhaAtual, usuario.getSenhaHash())) {
            throw new IllegalArgumentException(
                    "Senha atual incorreta");
        }

        if (novaSenha.equals(senhaAtual)) {
            throw new IllegalArgumentException(
                    "A nova senha deve ser diferente da atual");
        }

        usuario.alterarSenhaHash(passwordEncoder.encode(novaSenha));
    }

    private static void validarNovaSenha(String senha) {

        if (senha == null || senha.isBlank() || senha.length() < 12
                || senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "A senha deve ter pelo menos 12 caracteres " +
                            "e no máximo 72 bytes");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String login) {

        String loginNormalizado;

        try {
            loginNormalizado = Usuario.normalizarLogin(login);
        } catch (IllegalArgumentException e) {
            throw new UsernameNotFoundException(
                    "Usuário não encontrado");
        }

        Usuario usuario = usuarioRepository
                .findByLogin(loginNormalizado)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Usuário não encontrado"));

        return User.withUsername(usuario.getLogin())
                .password(usuario.getSenhaHash())
                .roles(usuario.getPerfil().name())
                .disabled(!usuario.isAtivo())
                .build();
    }
}
