package br.com.vitordiego.pedidos.pagamento;

public record PagamentoRequest(
        Long pedidoId,
        FormaPagamento formaPagamento
) {
}