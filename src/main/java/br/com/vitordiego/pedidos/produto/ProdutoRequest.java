package br.com.vitordiego.pedidos.produto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProdutoRequest(
        String nome,
        String marca,
        String embalagem,
        BigDecimal preco,
        TipoProduto tipoProduto,
        Long categoriaId,
        LocalDate dataValidade
) {
}