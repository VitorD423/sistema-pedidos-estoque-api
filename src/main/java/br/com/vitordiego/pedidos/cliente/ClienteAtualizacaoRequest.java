package br.com.vitordiego.pedidos.cliente;

public record ClienteAtualizacaoRequest(
        String nomeCompleto,
        String email,
        String telefone
) {
}