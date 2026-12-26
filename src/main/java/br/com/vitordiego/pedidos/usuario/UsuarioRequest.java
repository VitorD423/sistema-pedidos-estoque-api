package br.com.vitordiego.pedidos.usuario;

import io.swagger.v3.oas.annotations.media.Schema;

public record UsuarioRequest(

        String login,

        @Schema(
                accessMode = Schema.AccessMode.WRITE_ONLY,
                format = "password"
        )
        String senha

) {
}