package br.com.vitordiego.pedidos.estoque;


import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;


public class EstoqueService {

    private final Map<Long, Estoque> estoques = new HashMap<>();

    public void cadastrarEstoque(Estoque estoque) {

        if (estoque == null) {
            throw new IllegalArgumentException("Estoque é obrigatório");
        }

        Long idProduto = estoque.getProduto().getId();

        if (estoques.containsKey(idProduto)) {
            throw new IllegalStateException(
                    "Produto já possui estoque cadastrado");
        }

        estoques.put(idProduto, estoque);
    }

    public Estoque buscarPorId(Long idProduto) {

        if (idProduto == null) {
            throw new IllegalArgumentException("ID é obrigatório");
        }

        Estoque estoque = estoques.get(idProduto);

        if (estoque == null) {
            throw new IllegalStateException("Estoque não encontrado");
        }

        return estoque;
    }

    public Estoque buscarPorSku(String sku) {

        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("SKU é obrigatório");
        }

        for (Estoque estoque : estoques.values()) {
            if (estoque.getProduto().getSku().equalsIgnoreCase(sku)) {
                return estoque;
            }
        }

        throw new IllegalStateException("Estoque não encontrado");
    }

    public List<Estoque> listarEstoques() {
        return new ArrayList<>(estoques.values());
    }

    public List<Estoque> listarEstoquesParaReposicao() {
        return estoques.values()
                .stream()
                .filter(Estoque::precisaReposicao)
                .toList();
    }

    public void adicionarEstoque(Long idProduto, int quantidade) {
        Estoque estoque = buscarPorId(idProduto);
        estoque.adicionarEstoque(quantidade);
    }

    public void reservar(Long idProduto, int quantidade) {
        Estoque estoque = buscarPorId(idProduto);

        if (!estoque.getProduto().isAtivo()) {
            throw new IllegalStateException("Produto está inativo");
        }

        estoque.reservar(quantidade);
    }

    public void liberarReserva(Long idProduto, int quantidade) {
        Estoque estoque = buscarPorId(idProduto);
        estoque.liberarReserva(quantidade);
    }

    public void baixarEstoque(Long idProduto, int quantidade) {
        Estoque estoque = buscarPorId(idProduto);
        estoque.baixarEstoque(quantidade);
    }
}

