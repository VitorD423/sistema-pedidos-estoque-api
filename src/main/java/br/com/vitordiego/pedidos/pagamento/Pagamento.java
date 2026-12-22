package br.com.vitordiego.pedidos.pagamento;

import br.com.vitordiego.pedidos.pedido.Pedido;
import br.com.vitordiego.pedidos.pedido.StatusPedido;
import br.com.vitordiego.pedidos.produto.GeradorId;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Pagamento {

    private final long id;
    private final long idPedido;
    private final BigDecimal valor;
    private final FormaPagamento formaPagamento;
    private final LocalDateTime dataCriacao;
    private StatusPagamento status = StatusPagamento.PENDENTE;

    public Pagamento(Pedido pedido, FormaPagamento formaPagamento) {

        if (pedido == null) {
            throw new IllegalArgumentException("Pedido é obrigatório");
        }

        if (pedido.getStatus() != StatusPedido.AGUARDANDO_PAGAMENTO) {
            throw new IllegalStateException(
                    "Pedido não está aguardando pagamento");
        }

        if (formaPagamento == null) {
            throw new IllegalArgumentException(
                    "Forma de pagamento é obrigatória");
        }

        BigDecimal total = pedido.calcularTotal();

        if (total.signum() <= 0) {
            throw new IllegalStateException("Valor do pedido inválido");
        }

        this.id = GeradorId.gerar();
        this.idPedido = pedido.getId();
        this.valor = total;
        this.formaPagamento = formaPagamento;
        this.dataCriacao = LocalDateTime.now();
    }

    public long getId() {
        return id;
    }

    public long getIdPedido() {
        return idPedido;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public StatusPagamento getStatus() {
        return status;
    }

    void aprovar() {
        verificarPagamentoPendente();
        this.status = StatusPagamento.APROVADO;
    }

    void recusar() {
        verificarPagamentoPendente();
        this.status = StatusPagamento.RECUSADO;
    }

    void reembolsar() {
        if (status != StatusPagamento.APROVADO) {
            throw new IllegalStateException(
                    "Somente pagamentos aprovados podem ser reembolsados");
        }

        this.status = StatusPagamento.REEMBOLSADO;
    }

    private void verificarPagamentoPendente() {
        if (status != StatusPagamento.PENDENTE) {
            throw new IllegalStateException("Pagamento não está pendente");
        }
    }

    void cancelar() {
        verificarPagamentoPendente();
        this.status = StatusPagamento.CANCELADO;
    }
}