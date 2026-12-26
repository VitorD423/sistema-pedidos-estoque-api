package br.com.vitordiego.pedidos.usuario;

public record UsuarioResponse(
        Long id,
        String login,
        PerfilUsuario perfil,
        boolean ativo
) {

    public static UsuarioResponse de(Usuario usuario) {

        return new UsuarioResponse(
                usuario.getId(),
                usuario.getLogin(),
                usuario.getPerfil(),
                usuario.isAtivo()
        );
    }
}