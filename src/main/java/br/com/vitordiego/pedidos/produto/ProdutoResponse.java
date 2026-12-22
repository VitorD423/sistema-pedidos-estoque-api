package br.com.vitordiego.pedidos.produto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProdutoResponse(
        Long id,
        String sku,
        String nome,
        String marca,
        String embalagem,
        BigDecimal preco,
        LocalDate dataValidade,
        TipoProduto tipoProduto,
        StatusProduto status,
        Long categoriaId,
        String categoriaNome
) {

    public static ProdutoResponse de(Produto produto) {
        return new ProdutoResponse(
                produto.getId(),
                produto.getSku(),
                produto.getNome(),
                produto.getMarca(),
                produto.getEmbalagem(),
                produto.getPreco(),
                produto.getDataValidade(),
                produto.getTipoProduto(),
                produto.getStatus(),
                produto.getCategoria().getId(),
                produto.getCategoria().getNome()
        );
    }
}