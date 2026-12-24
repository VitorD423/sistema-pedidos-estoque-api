package br.com.vitordiego.pedidos.pedido;

import br.com.vitordiego.pedidos.cliente.Cliente;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "pedido_seq"
    )
    @SequenceGenerator(
            name = "pedido_seq",
            sequenceName = "pedido_seq",
            allocationSize = 1
    )
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false,
            updatable = false)
    private Cliente cliente;

    @Column(name = "data_criacao", nullable = false,
            updatable = false)
    private LocalDateTime dataCriacao;

    @OneToMany(
            mappedBy = "pedido",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("id ASC")
    private List<ItemPedido> itens = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPedido status = StatusPedido.PENDENTE;

    @Version
    @Column(nullable = false)
    private Long versao;

    protected Pedido() {
    }

    public Pedido(Cliente cliente) {

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "Cliente é obrigatório");
        }

        this.cliente = cliente;
        this.dataCriacao = LocalDateTime.now();
    }

    public BigDecimal calcularTotal() {

        return itens.stream()
                .map(ItemPedido::calcularSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getId() {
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
            throw new IllegalArgumentException(
                    "Item é obrigatório");
        }

        for (ItemPedido existente : itens) {

            if (Objects.equals(
                    existente.getProduto().getId(),
                    item.getProduto().getId())) {

                throw new IllegalStateException(
                        "Produto já adicionado ao pedido");
            }
        }

        item.vincularPedido(this);
        itens.add(item);
    }

    void removerItem(ItemPedido item) {

        verificarPedidoPendente();

        if (!itens.remove(item)) {
            throw new IllegalStateException(
                    "Item não encontrado");
        }

        item.desvincularPedido();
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