package br.com.vitordiego.pedidos.estoque;

import br.com.vitordiego.pedidos.categoria.Categoria;
import br.com.vitordiego.pedidos.produto.Produto;
import br.com.vitordiego.pedidos.produto.TipoProduto;

import java.math.BigDecimal;
import java.time.LocalDate;

    public class EstoqueTest {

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

            Estoque estoque = new Estoque(arroz, 100, 20, "A01");

            exibirEstoque(estoque);

            estoque.adicionarEstoque(50);
            exibirEstoque(estoque);

            estoque.reservar(30);
            exibirEstoque(estoque);

            estoque.liberarReserva(10);
            exibirEstoque(estoque);

            estoque.baixarEstoque(20);
            exibirEstoque(estoque);

            System.out.println("\nTESTES DE VALIDAÇÃO");

            try {
                estoque.reservar(200);
            } catch (IllegalStateException e) {
                System.out.println(e.getMessage());
            }

            try {
                estoque.adicionarEstoque(-10);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }

            try {
                estoque.liberarReserva(50);
            } catch (IllegalStateException e) {
                System.out.println(e.getMessage());
            }

            try {
                estoque.baixarEstoque(50);
            } catch (IllegalStateException e) {
                System.out.println(e.getMessage());
            }

            exibirEstoque(estoque);
        }

        private static void exibirEstoque(Estoque estoque) {
            System.out.println("-----------------------");
            System.out.println("Físico: " + estoque.getQuantidadeFisica());
            System.out.println("Reservado: " + estoque.getQuantidadeReservada());
            System.out.println("Disponível: " + estoque.getQuantidadeDisponivel());
            System.out.println("Precisa reposição: " + estoque.precisaReposicao());
        }


    }

