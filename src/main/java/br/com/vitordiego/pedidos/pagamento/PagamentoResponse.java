package br.com.vitordiego.pedidos.pagamento;

import br.com.vitordiego.pedidos.pedido.StatusPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagamentoResponse(
        Long id,
        Long pedidoId,
        BigDecimal valor,
        FormaPagamento formaPagamento,
        LocalDateTime dataCriacao,
        StatusPagamento status,
        StatusPedido statusPedido
) {

    public static PagamentoResponse de(Pagamento pagamento) {

        return new PagamentoResponse(
                pagamento.getId(),
                pagamento.getIdPedido(),
                pagamento.getValor(),
                pagamento.getFormaPagamento(),
                pagamento.getDataCriacao(),
                pagamento.getStatus(),
                pagamento.getPedido().getStatus()
        );
    }
}