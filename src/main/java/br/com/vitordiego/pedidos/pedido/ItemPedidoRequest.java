package br.com.vitordiego.pedidos.pedido;

public record ItemPedidoRequest(
        Long produtoId,
        int quantidade
) {
}