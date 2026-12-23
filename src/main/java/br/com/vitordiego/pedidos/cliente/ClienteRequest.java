package br.com.vitordiego.pedidos.cliente;

public record ClienteRequest(
        String nomeCompleto,
        String cpf,
        String email,
        String telefone
) {
}