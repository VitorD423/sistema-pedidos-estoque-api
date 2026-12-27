package br.com.vitordiego.pedidos.usuario;

import jakarta.persistence.*;

import java.util.Locale;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "usuario_seq"
    )
    @SequenceGenerator(
            name = "usuario_seq",
            sequenceName = "usuario_seq",
            allocationSize = 1
    )
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String login;

    @Column(name = "senha_hash", nullable = false, length = 255)
    private String senhaHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PerfilUsuario perfil;

    @Column(nullable = false)
    private boolean ativo = true;

    protected Usuario() {
    }

    Usuario(String login, String senhaHash,
            PerfilUsuario perfil) {

        this.login = normalizarLogin(login);

        if (senhaHash == null || senhaHash.isBlank()) {
            throw new IllegalArgumentException(
                    "Senha protegida é obrigatória");
        }

        if (perfil == null) {
            throw new IllegalArgumentException(
                    "Perfil é obrigatório");
        }

        this.senhaHash = senhaHash;
        this.perfil = perfil;
    }

    static String normalizarLogin(String login) {

        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException(
                    "Login é obrigatório");
        }

        String normalizado = login.trim()
                .toLowerCase(Locale.ROOT);

        if (!normalizado.matches("[a-z0-9._-]{3,80}")) {
            throw new IllegalArgumentException(
                    "Login inválido");
        }

        return normalizado;
    }

    void alterarSenhaHash(String senhaHash) {
        if (senhaHash == null || senhaHash.isBlank()) {
            throw new IllegalArgumentException(
                    "Senha protegida é obrigatória");
        }

        this.senhaHash = senhaHash;
    }

    public Long getId() {
        return id;
    }

    public String getLogin() {
        return login;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public PerfilUsuario getPerfil() {
        return perfil;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void ativar() {
        this.ativo = true;
    }

    public void desativar() {
        this.ativo = false;
    }
}
