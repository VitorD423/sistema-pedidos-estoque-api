package br.com.vitordiego.pedidos.cliente;

public record EnderecoRequest(
        String cep,
        String rua,
        String numero,
        String complemento,
        String bairro,
        String cidade,
        String estado
) {
}