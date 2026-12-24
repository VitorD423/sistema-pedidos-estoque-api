package br.com.vitordiego.pedidos.pedido;

import br.com.vitordiego.pedidos.produto.Produto;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(
        name = "itens_pedido",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_item_pedido_produto",
                columnNames = {"pedido_id", "produto_id"}
        )
)
public class ItemPedido {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "item_pedido_seq"
    )
    @SequenceGenerator(
            name = "item_pedido_seq",
            sequenceName = "item_pedido_seq",
            allocationSize = 1
    )
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "produto_id", nullable = false,
            updatable = false)
    private Produto produto;

    @Column(nullable = false)
    private int quantidade;

    @Column(name = "preco_unitario", nullable = false,
            precision = 19, scale = 2, updatable = false)
    private BigDecimal precoUnitario;

    protected ItemPedido() {
    }

    public ItemPedido(Produto produto, int quantidade) {

        if (produto == null) {
            throw new IllegalArgumentException(
                    "Produto é obrigatório");
        }

        if (quantidade <= 0) {
            throw new IllegalArgumentException(
                    "Quantidade deve ser maior que zero");
        }

        if (!produto.isAtivo()) {
            throw new IllegalStateException(
                    "Produto está inativo");
        }

        this.produto = produto;
        this.quantidade = quantidade;
        this.precoUnitario = produto.getPreco();
    }

    void vincularPedido(Pedido pedido) {

        if (this.pedido != null && this.pedido != pedido) {
            throw new IllegalStateException(
                    "Item já pertence a outro pedido");
        }

        this.pedido = pedido;
    }

    void desvincularPedido() {
        this.pedido = null;
    }

    public BigDecimal calcularSubtotal() {
        return precoUnitario.multiply(
                BigDecimal.valueOf(quantidade));
    }

    void alterarQuantidade(int novaQuantidade) {

        if (novaQuantidade <= 0) {
            throw new IllegalArgumentException(
                    "Quantidade deve ser maior que zero");
        }

        this.quantidade = novaQuantidade;
    }

    public Long getId() {
        return id;
    }

    public Produto getProduto() {
        return produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    @Override
    public String toString() {
        return "ItemPedido{" +
                "id=" + id +
                ", quantidade=" + quantidade +
                ", precoUnitario=" + precoUnitario +
                '}';
    }
}