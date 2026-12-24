package br.com.vitordiego.pedidos.pagamento;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface PagamentoRepository
        extends JpaRepository<Pagamento, Long> {

    boolean existsByPedido_IdAndStatusIn(
            Long idPedido,
            List<StatusPagamento> status);

    List<Pagamento> findAllByPedido_IdAndStatus(
            Long idPedido,
            StatusPagamento status);

    @Query("""
            SELECT p.pedido.id FROM Pagamento p
            WHERE p.id = :id
            """)
    Optional<Long> buscarIdPedido(@Param("id") Long id);

    List<Pagamento> findAllByPedido_IdOrderByIdAsc(Long idPedido);


}