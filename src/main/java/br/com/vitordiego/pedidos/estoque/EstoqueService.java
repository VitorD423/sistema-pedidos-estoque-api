package br.com.vitordiego.pedidos.estoque;

import br.com.vitordiego.pedidos.produto.Produto;
import br.com.vitordiego.pedidos.produto.ProdutoRepository;
import br.com.vitordiego.pedidos.excecao.RecursoNaoEncontradoException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EstoqueService {

    private final EstoqueRepository estoqueRepository;
    private final ProdutoRepository produtoRepository;

    public EstoqueService(EstoqueRepository estoqueRepository,
                          ProdutoRepository produtoRepository) {
        this.estoqueRepository = estoqueRepository;
        this.produtoRepository = produtoRepository;
    }

    public Estoque cadastrarEstoque(Long idProduto,
                                    int quantidadeFisica,
                                    int estoqueMinimo,
                                    String localizacao) {

        if (idProduto == null) {
            throw new IllegalArgumentException("ID é obrigatório");
        }

        Produto produto = produtoRepository.findById(idProduto)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Produto não encontrado"));

        Estoque estoque = new Estoque(
                produto,
                quantidadeFisica,
                estoqueMinimo,
                localizacao
        );

        return cadastrarEstoque(estoque);
    }

    public Estoque cadastrarEstoque(Estoque estoque) {

        if (estoque == null) {
            throw new IllegalArgumentException(
                    "Estoque é obrigatório");
        }

        Long idProduto = estoque.getProduto().getId();

        if (idProduto == null ||
                !produtoRepository.existsById(idProduto)) {

            throw new IllegalStateException(
                    "Produto não cadastrado");
        }

        if (estoqueRepository.existsById(idProduto)) {
            throw new IllegalStateException(
                    "Produto já possui estoque cadastrado");
        }

        return estoqueRepository.save(estoque);
    }

    @Transactional(readOnly = true)
    public Estoque buscarPorId(Long idProduto) {

        if (idProduto == null) {
            throw new IllegalArgumentException("ID é obrigatório");
        }

        return estoqueRepository.findById(idProduto)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Estoque não encontrado"));
    }

    @Transactional(readOnly = true)
    public Estoque buscarPorSku(String sku) {

        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException(
                    "SKU é obrigatório");
        }

        return estoqueRepository
                .findByProduto_SkuIgnoreCase(sku)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Estoque não encontrado"));
    }

    @Transactional(readOnly = true)
    public List<Estoque> listarEstoques() {
        return estoqueRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Estoque> listarEstoquesParaReposicao() {
        return estoqueRepository.listarParaReposicao();
    }

    public void adicionarEstoque(Long idProduto, int quantidade) {

        Estoque estoque = buscarPorId(idProduto);

        estoque.adicionarEstoque(quantidade);
    }

    public void reservar(Long idProduto, int quantidade) {

        Estoque estoque = buscarPorId(idProduto);

        if (!estoque.getProduto().isAtivo()) {
            throw new IllegalStateException(
                    "Produto está inativo");
        }

        estoque.reservar(quantidade);
    }

    public void liberarReserva(Long idProduto, int quantidade) {

        Estoque estoque = buscarPorId(idProduto);

        estoque.liberarReserva(quantidade);
    }

    public void baixarEstoque(Long idProduto, int quantidade) {

        Estoque estoque = buscarPorId(idProduto);

        estoque.baixarEstoque(quantidade);
    }

    public EstoqueResponse cadastrar(EstoqueRequest dados) {

        return EstoqueResponse.de(cadastrarEstoque(
                dados.produtoId(),
                dados.quantidadeFisica(),
                dados.estoqueMinimo(),
                dados.localizacao()
        ));
    }

    @Transactional(readOnly = true)
    public List<EstoqueResponse> listar() {

        return listarEstoques().stream()
                .map(EstoqueResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EstoqueResponse> listarReposicao() {

        return listarEstoquesParaReposicao().stream()
                .map(EstoqueResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public EstoqueResponse consultarPorId(Long idProduto) {

        return EstoqueResponse.de(buscarPorId(idProduto));
    }

    @Transactional(readOnly = true)
    public EstoqueResponse consultarPorSku(String sku) {

        return EstoqueResponse.de(buscarPorSku(sku));
    }

    public EstoqueResponse registrarEntrada(Long idProduto,
                                            int quantidade) {

        adicionarEstoque(idProduto, quantidade);

        return EstoqueResponse.de(buscarPorId(idProduto));
    }
}