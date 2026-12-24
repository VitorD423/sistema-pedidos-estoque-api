package br.com.vitordiego.pedidos.pedido;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PedidoRepository
        extends JpaRepository<Pedido, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Pedido p WHERE p.id = :id")
    Optional<Pedido> buscarParaAtualizar(
            @Param("id") Long id);

    @Query("""
            SELECT p.id FROM Pedido p
            WHERE p.status IN :status
            AND p.dataCriacao <= :limite
            ORDER BY p.id
            """)
    List<Long> buscarIdsExpiraveis(
            @Param("status") List<StatusPedido> status,
            @Param("limite") LocalDateTime limite);

    @Query("""
        SELECT SUM(i.precoUnitario * i.quantidade)
        FROM ItemPedido i
        WHERE i.pedido.status = :status
        """)
    BigDecimal somarTotalVendas(
            @Param("status") StatusPedido status);

    @Query("""
        SELECT p.status AS status,
               COUNT(p.id) AS quantidade
        FROM Pedido p
        GROUP BY p.status
        """)
    List<ContagemStatus> contarPorStatus();

    @Query("""
        SELECT i.produto.sku AS sku,
               SUM(i.quantidade) AS quantidade
        FROM ItemPedido i
        WHERE i.pedido.status = :status
        GROUP BY i.produto.sku
        ORDER BY i.produto.sku
        """)
    List<VendaSku> somarQuantidadePorSku(
            @Param("status") StatusPedido status);

    interface ContagemStatus {
        StatusPedido getStatus();
        Long getQuantidade();
    }

    interface VendaSku {
        String getSku();
        Long getQuantidade();
    }
}