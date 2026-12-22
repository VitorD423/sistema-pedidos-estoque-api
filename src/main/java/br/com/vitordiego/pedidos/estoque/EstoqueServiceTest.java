package br.com.vitordiego.pedidos.estoque;

import br.com.vitordiego.pedidos.categoria.Categoria;
import br.com.vitordiego.pedidos.produto.Produto;
import br.com.vitordiego.pedidos.produto.TipoProduto;

import java.math.BigDecimal;
import java.time.LocalDate;

    public class EstoqueServiceTest {

        public static void main(String[] args) {

            Categoria alimentos = new Categoria("Alimentos");

            Produto arroz = new Produto(
                    "Arroz", "Tio João", "1 kg",
                    new BigDecimal("6.99"),
                    TipoProduto.PERECIVEL,
                    alimentos,
                    LocalDate.now().plusMonths(6)
            );

            Produto feijao = new Produto(
                    "Feijão", "Camil", "1 kg",
                    new BigDecimal("8.99"),
                    TipoProduto.PERECIVEL,
                    alimentos,
                    LocalDate.now().plusMonths(6)
            );

            EstoqueService service = new EstoqueService();

            service.cadastrarEstoque(
                    new Estoque(arroz, 100, 20, "A01")
            );

            service.cadastrarEstoque(
                    new Estoque(feijao, 10, 20, "A02")
            );

            System.out.println("BUSCA POR ID");
            System.out.println(service.buscarPorId(arroz.getId()));

            System.out.println("\nBUSCA POR SKU");
            System.out.println(service.buscarPorSku(feijao.getSku()));

            System.out.println("\nMOVIMENTAÇÕES");

            service.adicionarEstoque(arroz.getId(), 50);
            service.reservar(arroz.getId(), 30);
            service.liberarReserva(arroz.getId(), 10);
            service.baixarEstoque(arroz.getId(), 20);

            System.out.println("\nTODOS OS ESTOQUES");

            service.listarEstoques()
                    .forEach(System.out::println);

            System.out.println("\nESTOQUES PARA REPOSIÇÃO");

            service.listarEstoquesParaReposicao()
                    .forEach(System.out::println);

            System.out.println("\nTESTE DE PRODUTO INATIVO");

            arroz.desativar();

            try {
                service.reservar(arroz.getId(), 10);
            } catch (IllegalStateException e) {
                System.out.println(e.getMessage());
            }
        }
    }
