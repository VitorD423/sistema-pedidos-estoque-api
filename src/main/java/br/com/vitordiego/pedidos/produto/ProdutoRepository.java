package br.com.vitordiego.pedidos.produto;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ProdutoRepository
        extends JpaRepository<Produto, Long> {

    Optional<Produto> findBySkuIgnoreCase(String sku);
}