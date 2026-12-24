package br.com.vitordiego.pedidos.pagamento;

import br.com.vitordiego.pedidos.pedido.Pedido;
import br.com.vitordiego.pedidos.pedido.StatusPedido;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pagamentos")
public class Pagamento {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "pagamento_seq"
    )
    @SequenceGenerator(
            name = "pagamento_seq",
            sequenceName = "pagamento_seq",
            allocationSize = 1
    )
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false,
            updatable = false)
    private Pedido pedido;

    @Column(nullable = false, precision = 19,
            scale = 2, updatable = false)
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    @Column(name = "forma_pagamento", nullable = false,
            updatable = false)
    private FormaPagamento formaPagamento;

    @Column(name = "data_criacao", nullable = false,
            updatable = false)
    private LocalDateTime dataCriacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPagamento status = StatusPagamento.PENDENTE;

    @Version
    @Column(nullable = false)
    private Long versao;

    protected Pagamento() {
    }

    public Pagamento(Pedido pedido, FormaPagamento formaPagamento) {

        if (pedido == null) {
            throw new IllegalArgumentException(
                    "Pedido é obrigatório");
        }

        if (pedido.getStatus()
                != StatusPedido.AGUARDANDO_PAGAMENTO) {

            throw new IllegalStateException(
                    "Pedido não está aguardando pagamento");
        }

        if (formaPagamento == null) {
            throw new IllegalArgumentException(
                    "Forma de pagamento é obrigatória");
        }

        BigDecimal total = pedido.calcularTotal();

        if (total.signum() <= 0) {
            throw new IllegalStateException(
                    "Valor do pedido inválido");
        }

        this.pedido = pedido;
        this.valor = total;
        this.formaPagamento = formaPagamento;
        this.dataCriacao = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Long getIdPedido() {
        return pedido.getId();
    }

    public Pedido getPedido() {
        return pedido;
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
            throw new IllegalStateException(
                    "Pagamento não está pendente");
        }
    }

    void cancelar() {

        verificarPagamentoPendente();

        this.status = StatusPagamento.CANCELADO;
    }
}