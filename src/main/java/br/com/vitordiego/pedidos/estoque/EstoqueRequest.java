package br.com.vitordiego.pedidos.estoque;

public record EstoqueRequest(
        Long produtoId,
        int quantidadeFisica,
        int estoqueMinimo,
        String localizacao
) {
}