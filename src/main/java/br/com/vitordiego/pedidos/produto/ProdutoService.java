package br.com.vitordiego.pedidos.produto;

import br.com.vitordiego.pedidos.categoria.Categoria;
import br.com.vitordiego.pedidos.categoria.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import br.com.vitordiego.pedidos.excecao.RecursoNaoEncontradoException;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProdutoService(ProdutoRepository produtoRepository,
                          CategoriaRepository categoriaRepository) {
        this.produtoRepository = produtoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional
    public ProdutoResponse cadastrar(ProdutoRequest dados) {

        if (dados.categoriaId() == null) {
            throw new IllegalArgumentException(
                    "ID da categoria é obrigatório");
        }

        Categoria categoria = categoriaRepository
                .findById(dados.categoriaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Categoria não encontrada"));

        Produto produto = new Produto(
                dados.nome(),
                dados.marca(),
                dados.embalagem(),
                dados.preco(),
                dados.tipoProduto(),
                categoria,
                dados.dataValidade()
        );

        return ProdutoResponse.de(produtoRepository.save(produto));
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponse> listar() {
        return produtoRepository.findAll()
                .stream()
                .map(ProdutoResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<ProdutoResponse> buscarPorSku(String sku) {
        return produtoRepository.findBySkuIgnoreCase(sku)
                .map(ProdutoResponse::de);
    }

    @Transactional
    public Optional<ProdutoResponse> alterarPreco(Long id,
                                                  BigDecimal novoPreco) {
        return produtoRepository.findById(id)
                .map(produto -> {
                    produto.alterarPreco(novoPreco);
                    return ProdutoResponse.de(produto);
                });
    }

    @Transactional
    public Optional<ProdutoResponse> ativar(Long id) {
        return produtoRepository.findById(id)
                .map(produto -> {
                    produto.ativar();
                    return ProdutoResponse.de(produto);
                });
    }

    @Transactional
    public Optional<ProdutoResponse> desativar(Long id) {
        return produtoRepository.findById(id)
                .map(produto -> {
                    produto.desativar();
                    return ProdutoResponse.de(produto);
                });
    }
}