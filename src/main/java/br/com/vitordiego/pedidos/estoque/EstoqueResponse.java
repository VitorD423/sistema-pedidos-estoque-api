package br.com.vitordiego.pedidos.estoque;

public record EstoqueResponse(
        Long produtoId,
        String sku,
        String nomeProduto,
        int quantidadeFisica,
        int quantidadeReservada,
        int quantidadeDisponivel,
        int estoqueMinimo,
        String localizacao,
        boolean precisaReposicao
) {

    public static EstoqueResponse de(Estoque estoque) {
        return new EstoqueResponse(
                estoque.getProduto().getId(),
                estoque.getProduto().getSku(),
                estoque.getProduto().getNome(),
                estoque.getQuantidadeFisica(),
                estoque.getQuantidadeReservada(),
                estoque.getQuantidadeDisponivel(),
                estoque.getEstoqueMinimo(),
                estoque.getLocalizacao(),
                estoque.precisaReposicao()
        );
    }
}