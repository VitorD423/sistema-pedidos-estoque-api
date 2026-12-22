package br.com.vitordiego.pedidos.estoque;

import br.com.vitordiego.pedidos.produto.Produto;

public class Estoque {
    private final Produto produto;
    private int quantidadeFisica;
    private int quantidadeReservada;
    private int estoqueMinimo;
    private String localizacao;

    public Estoque(Produto produto, int quantidadeFisica,
                   int estoqueMinimo, String localizacao) {

        if (produto == null) {
            throw new IllegalArgumentException("Produto é obrigatório");
        }

        if (quantidadeFisica < 0) {
            throw new IllegalArgumentException("Quantidade física não pode ser negativa");
        }

        if (estoqueMinimo < 0) {
            throw new IllegalArgumentException("Estoque mínimo não pode ser negativo");
        }

        if (localizacao == null || localizacao.isBlank()) {
            throw new IllegalArgumentException("Localização é obrigatória");
        }

        this.produto = produto;
        this.quantidadeFisica = quantidadeFisica;
        this.estoqueMinimo = estoqueMinimo;
        this.localizacao = localizacao;
        this.quantidadeReservada = 0;
    }
    public int getQuantidadeDisponivel() {
        return quantidadeFisica - quantidadeReservada;
    }

    public void adicionarEstoque(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException(
                    "Quantidade deve ser maior que zero");
        }

        this.quantidadeFisica += quantidade;
    }

    public void reservar(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException(
                    "Quantidade deve ser maior que zero");
        }

        if (quantidade > getQuantidadeDisponivel()) {
            throw new IllegalStateException(
                    "Estoque disponível insuficiente");
        }

        this.quantidadeReservada += quantidade;
    }

    public void liberarReserva(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException(
                    "Quantidade deve ser maior que zero");
        }

        if (quantidade > quantidadeReservada) {
            throw new IllegalStateException(
                    "Quantidade superior à reserva existente");
        }

        this.quantidadeReservada -= quantidade;
    }

    public void baixarEstoque(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException(
                    "Quantidade deve ser maior que zero");
        }

        if (quantidade > quantidadeReservada) {
            throw new IllegalStateException(
                    "Quantidade reservada insuficiente");
        }

        this.quantidadeFisica -= quantidade;
        this.quantidadeReservada -= quantidade;
    }

    public boolean precisaReposicao() {
        return getQuantidadeDisponivel() <= estoqueMinimo;
    }

    public Produto getProduto() {
        return produto;
    }

    public int getQuantidadeFisica() {
        return quantidadeFisica;
    }

    public int getQuantidadeReservada() {
        return quantidadeReservada;
    }

    public int getEstoqueMinimo() {
        return estoqueMinimo;
    }

    public String getLocalizacao() {
        return localizacao;
    }

    @Override
    public String toString() {
        return "Estoque{" +
                "produto=" + produto +
                ", quantidadeFisica=" + quantidadeFisica +
                ", quantidadeReservada=" + quantidadeReservada +
                ", estoqueMinimo=" + estoqueMinimo +
                ", localizacao='" + localizacao + '\'' +
                '}';
    }

}

