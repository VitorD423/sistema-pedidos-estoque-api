package br.com.vitordiego.pedidos.estoque;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface EstoqueRepository
        extends JpaRepository<Estoque, Long> {

    Optional<Estoque> findByProduto_SkuIgnoreCase(String sku);

    @Query("""
            SELECT e FROM Estoque e
            WHERE e.quantidadeFisica - e.quantidadeReservada
            <= e.estoqueMinimo
            """)
    List<Estoque> listarParaReposicao();
}