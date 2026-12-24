package br.com.vitordiego.pedidos.pedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
        Long id,
        Long clienteId,
        String clienteNome,
        LocalDateTime dataCriacao,
        LocalDateTime dataExpiracao,
        StatusPedido status,
        BigDecimal total,
        List<ItemResponse> itens
) {

    public static PedidoResponse de(Pedido pedido) {

        return new PedidoResponse(
                pedido.getId(),
                pedido.getCliente().getId(),
                pedido.getCliente().getNomeCompleto(),
                pedido.getDataCriacao(),
                pedido.getDataExpiracao(),
                pedido.getStatus(),
                pedido.calcularTotal(),
                pedido.getItens()
                        .stream()
                        .map(ItemResponse::de)
                        .toList()
        );
    }

    public record ItemResponse(
            Long produtoId,
            String sku,
            String nomeProduto,
            int quantidade,
            BigDecimal precoUnitario,
            BigDecimal subtotal
    ) {

        public static ItemResponse de(ItemPedido item) {

            return new ItemResponse(
                    item.getProduto().getId(),
                    item.getProduto().getSku(),
                    item.getProduto().getNome(),
                    item.getQuantidade(),
                    item.getPrecoUnitario(),
                    item.calcularSubtotal()
            );
        }
    }
}