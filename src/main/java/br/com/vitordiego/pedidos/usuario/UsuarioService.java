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

        if (senha == null || senha.length() < 12
                || senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "A senha deve ter pelo menos 12 caracteres " +
                            "e no máximo 72 bytes");
        }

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