package br.com.vitordiego.pedidos.produto;

import br.com.vitordiego.pedidos.categoria.Categoria;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;

@Entity
@Table(name = "produtos")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE,
            generator = "produto_seq")
    @SequenceGenerator(name = "produto_seq",
            sequenceName = "produto_seq",
            allocationSize = 1)
    private Long id;

    @Column(nullable = false, unique = true,
            updatable = false, length = 512)
    private String sku;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String marca;

    @Column(nullable = false)
    private String embalagem;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal preco;

    private LocalDate dataValidade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoProduto tipoProduto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusProduto status = StatusProduto.ATIVO;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    protected Produto() {
    }

    public Produto(String nome, String marca, String embalagem,
                   BigDecimal preco, TipoProduto tipoProduto,
                   Categoria categoria, LocalDate dataValidade) {

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                    "Nome do produto é obrigatório");
        }

        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException(
                    "Marca do produto é obrigatória");
        }

        if (embalagem == null || embalagem.isBlank()) {
            throw new IllegalArgumentException(
                    "Embalagem do produto é obrigatória");
        }

        validarPreco(preco);

        if (tipoProduto == null) {
            throw new IllegalArgumentException(
                    "Tipo do produto não pode ser nulo");
        }

        if (categoria == null) {
            throw new IllegalArgumentException(
                    "Categoria do produto não pode ser nula");
        }

        if (tipoProduto == TipoProduto.PERECIVEL) {
            if (dataValidade == null) {
                throw new IllegalArgumentException(
                        "Produtos perecíveis precisam de uma data de validade");
            }

            if (dataValidade.isBefore(LocalDate.now())) {
                throw new IllegalArgumentException(
                        "Data de validade não pode estar no passado");
            }
        }

        this.nome = nome;
        this.marca = marca;
        this.embalagem = embalagem;
        this.preco = preco;
        this.tipoProduto = tipoProduto;
        this.categoria = categoria;
        this.dataValidade = dataValidade;

        this.sku = gerarBaseSku(
                categoria.getNome(), nome, marca, embalagem);
    }

    @PrePersist
    private void finalizarSku() {
        this.sku = this.sku + "-" + formatarId(id);
    }

    private static String abreviar(String texto) {
        if (texto.length() <= 2) {
            return texto.toUpperCase(Locale.ROOT);
        }

        return texto.substring(0, 3).toUpperCase(Locale.ROOT);
    }

    private static String normalizarEmbalagem(String embalagem) {
        return embalagem.replace(" ", "")
                .toUpperCase(Locale.ROOT);
    }

    private static String formatarId(long id) {
        return String.format(Locale.ROOT, "%04d", id);
    }

    private static String gerarBaseSku(String categoria,
                                       String nome,
                                       String marca,
                                       String embalagem) {

        return abreviar(categoria) + "-"
                + abreviar(nome) + "-"
                + abreviar(marca) + "-"
                + normalizarEmbalagem(embalagem);
    }

    private static void validarPreco(BigDecimal preco) {
        if (preco == null || preco.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Preço deve ser maior que zero");
        }

        if (preco.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                    "Preço deve ter no máximo duas casas decimais");
        }
    }

    public void alterarPreco(BigDecimal novoPreco) {
        validarPreco(novoPreco);
        this.preco = novoPreco;
    }

    public void ativar() {
        this.status = StatusProduto.ATIVO;
    }

    public void desativar() {
        this.status = StatusProduto.INATIVO;
    }

    public boolean isAtivo() {
        return this.status == StatusProduto.ATIVO;
    }

    public Long getId() {
        return id;
    }

    public String getSku() {
        return id == null ? null : sku;
    }

    public String getNome() {
        return nome;
    }

    public String getMarca() {
        return marca;
    }

    public String getEmbalagem() {
        return embalagem;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public LocalDate getDataValidade() {
        return dataValidade;
    }

    public TipoProduto getTipoProduto() {
        return tipoProduto;
    }

    public StatusProduto getStatus() {
        return status;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    @Override
    public String toString() {
        return "Produto{" +
                "id=" + id +
                ", sku='" + getSku() + '\'' +
                ", nome='" + nome + '\'' +
                ", marca='" + marca + '\'' +
                ", embalagem='" + embalagem + '\'' +
                ", preco=" + preco +
                ", dataValidade=" + dataValidade +
                ", tipoProduto=" + tipoProduto +
                ", status=" + status +
                ", categoria=" + categoria +
                '}';
    }
}