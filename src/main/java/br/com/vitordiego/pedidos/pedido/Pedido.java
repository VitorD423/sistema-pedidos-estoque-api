package br.com.vitordiego.pedidos.pedido;

import br.com.vitordiego.pedidos.cliente.Cliente;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import br.com.vitordiego.pedidos.produto.GeradorId;
import java.math.BigDecimal;

public class Pedido {

    private final long id;
    private final Cliente cliente;
    private final LocalDateTime dataCriacao;
    private final List<ItemPedido> itens = new ArrayList<>();
    private StatusPedido status = StatusPedido.PENDENTE;


    public Pedido(Cliente cliente) {
        if (cliente == null){
            throw new IllegalArgumentException("Cliente é obrigatório");
        }

        this.id = GeradorId.gerar();
        this.cliente = cliente;
        this.dataCriacao = LocalDateTime.now();
    }

    public BigDecimal calcularTotal() {
        return itens.stream()
                .map(ItemPedido::calcularSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public long getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public List<ItemPedido> getItens() {
        return List.copyOf(itens);
    }

    void adicionarItem(ItemPedido item) {
        verificarPedidoPendente();

        if (item == null) {
            throw new IllegalArgumentException("Item é obrigatório");
        }

        for (ItemPedido existente : itens) {
            if (existente.getProduto().getId()
                    .equals(item.getProduto().getId())) {

                throw new IllegalStateException(
                        "Produto já adicionado ao pedido");
            }
        }

        itens.add(item);
    }

    void removerItem(ItemPedido item) {
        verificarPedidoPendente();

        if (!itens.remove(item)) {
            throw new IllegalStateException("Item não encontrado");
        }
    }

    private void verificarPedidoPendente() {
        if (status != StatusPedido.PENDENTE) {
            throw new IllegalStateException(
                    "Somente pedidos pendentes podem ser alterados");
        }
    }

    void finalizarPedido() {
        verificarPedidoPendente();

        if (itens.isEmpty()) {
            throw new IllegalStateException(
                    "Não é possível finalizar um pedido vazio");
        }

        this.status = StatusPedido.AGUARDANDO_PAGAMENTO;
    }

    void confirmarPagamento() {
        if (status != StatusPedido.AGUARDANDO_PAGAMENTO) {
            throw new IllegalStateException(
                    "Pedido não está aguardando pagamento");
        }

        this.status = StatusPedido.CONFIRMADO;
    }

    void cancelarPedido() {
        if (status == StatusPedido.CANCELADO) {
            throw new IllegalStateException(
                    "Pedido já está cancelado");
        }

        this.status = StatusPedido.CANCELADO;
    }

    public LocalDateTime getDataExpiracao() {
        return dataCriacao.plusMinutes(15);
    }

    boolean reservaExpirada(LocalDateTime agora) {

        return (status == StatusPedido.PENDENTE
                || status == StatusPedido.AGUARDANDO_PAGAMENTO)
                && !agora.isBefore(getDataExpiracao());
    }
}
