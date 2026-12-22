package br.com.vitordiego.pedidos.produto;

import br.com.vitordiego.pedidos.categoria.Categoria;
import java.math.BigDecimal;
import java.time.LocalDate;

public class ProdutoTest {

    public static void main(String[] args) {

        Categoria alimentos = new Categoria("Alimentos");

        Produto arroz = new Produto(
                "Arroz",
                "Tio João",
                "1 kg",
                new BigDecimal("6.99"),
                TipoProduto.PERECIVEL,
                alimentos,
                LocalDate.now().plusMonths(6)
        );

        System.out.println(arroz);

        arroz.alterarPreco(new BigDecimal("7.99"));
        System.out.println("Novo preço: " + arroz.getPreco());

        arroz.desativar();
        System.out.println("Status: " + arroz.getStatus());
        System.out.println("Ativo: " + arroz.isAtivo());

        arroz.ativar();
        System.out.println("Status: " + arroz.getStatus());
        System.out.println("Ativo: " + arroz.isAtivo());
    }
}