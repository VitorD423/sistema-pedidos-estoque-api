package br.com.vitordiego.pedidos.pedido;

import br.com.vitordiego.pedidos.cliente.Cliente;
import br.com.vitordiego.pedidos.cliente.ClienteService;
import br.com.vitordiego.pedidos.estoque.Estoque;
import br.com.vitordiego.pedidos.estoque.EstoqueService;
import br.com.vitordiego.pedidos.excecao.RecursoNaoEncontradoException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final EstoqueService estoqueService;
    private final ClienteService clienteService;
    private final ApplicationEventPublisher eventos;

    public PedidoService(PedidoRepository pedidoRepository,
                         EstoqueService estoqueService,
                         ClienteService clienteService,
                         ApplicationEventPublisher eventos) {

        this.pedidoRepository = pedidoRepository;
        this.estoqueService = estoqueService;
        this.clienteService = clienteService;
        this.eventos = eventos;
    }

    public Pedido criarPedido(Long idCliente) {

        Cliente cliente = clienteService.buscarPorId(idCliente);

        Pedido pedido = new Pedido(cliente);

        return pedidoRepository.save(pedido);
    }

    public Pedido buscarPorId(Long idPedido) {

        Pedido pedido = buscarPorIdInterno(idPedido);

        if (pedido.reservaExpirada(LocalDateTime.now())) {
            cancelarPedidoInterno(pedido);
        }

        return pedido;
    }

    private Pedido buscarPorIdInterno(Long idPedido) {

        if (idPedido == null) {
            throw new IllegalArgumentException(
                    "ID é obrigatório");
        }

        return pedidoRepository.buscarParaAtualizar(idPedido)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Pedido não encontrado"));
    }

    private Pedido buscarPedidoParaOperacao(Long idPedido) {

        Pedido pedido = buscarPorIdInterno(idPedido);

        if (pedido.reservaExpirada(LocalDateTime.now())) {
            throw new IllegalStateException(
                    "A reserva do pedido expirou");
        }

        return pedido;
    }

    public Pedido buscarParaPagamento(Long idPedido) {

        return buscarPedidoParaOperacao(idPedido);
    }

    public void adicionarItem(Long idPedido, Long idProduto,
                              int quantidade) {

        Pedido pedido = buscarPedidoParaOperacao(idPedido);

        verificarPendente(pedido);

        Estoque estoque = estoqueService.buscarPorId(idProduto);

        ItemPedido item = new ItemPedido(
                estoque.getProduto(), quantidade
        );

        estoqueService.reservar(idProduto, quantidade);

        pedido.adicionarItem(item);
    }

    private ItemPedido buscarItem(Pedido pedido, Long idProduto) {

        if (idProduto == null) {
            throw new IllegalArgumentException(
                    "ID do produto é obrigatório");
        }

        return pedido.getItens()
                .stream()
                .filter(item -> item.getProduto()
                        .getId().equals(idProduto))
                .findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Item não encontrado no pedido"));
    }

    private void verificarPendente(Pedido pedido) {

        if (pedido.getStatus() != StatusPedido.PENDENTE) {
            throw new IllegalStateException(
                    "Pedido não está pendente");
        }
    }

    public void removerItem(Long idPedido, Long idProduto) {

        Pedido pedido = buscarPedidoParaOperacao(idPedido);

        verificarPendente(pedido);

        ItemPedido item = buscarItem(pedido, idProduto);

        estoqueService.liberarReserva(
                idProduto, item.getQuantidade());

        pedido.removerItem(item);
    }

    public void alterarQuantidade(Long idPedido,
                                  Long idProduto,
                                  int novaQuantidade) {

        Pedido pedido = buscarPedidoParaOperacao(idPedido);

        verificarPendente(pedido);

        if (novaQuantidade <= 0) {
            throw new IllegalArgumentException(
                    "Quantidade deve ser maior que zero");
        }

        ItemPedido item = buscarItem(pedido, idProduto);

        int diferenca = novaQuantidade - item.getQuantidade();

        if (diferenca > 0) {

            estoqueService.reservar(idProduto, diferenca);

        } else if (diferenca < 0) {

            estoqueService.liberarReserva(idProduto, -diferenca);
        }

        item.alterarQuantidade(novaQuantidade);
    }

    public void finalizarPedido(Long idPedido) {

        Pedido pedido = buscarPedidoParaOperacao(idPedido);

        pedido.finalizarPedido();
    }

    public void confirmarPagamento(Long idPedido) {

        Pedido pedido = buscarPedidoParaOperacao(idPedido);

        if (pedido.getStatus()
                != StatusPedido.AGUARDANDO_PAGAMENTO) {

            throw new IllegalStateException(
                    "Pedido não está aguardando pagamento");
        }

        for (ItemPedido item : itensOrdenados(pedido)) {

            estoqueService.baixarEstoque(
                    item.getProduto().getId(),
                    item.getQuantidade()
            );
        }

        pedido.confirmarPagamento();
    }

    public void cancelarPedido(Long idPedido) {

        Pedido pedido = buscarPorIdInterno(idPedido);

        if (pedido.getStatus() == StatusPedido.CONFIRMADO) {
            throw new IllegalStateException(
                    "Pedidos confirmados devem ser reembolsados");
        }

        cancelarPedidoInterno(pedido);
    }

    public void cancelarPedidoPorReembolso(Long idPedido) {

        Pedido pedido = buscarPorIdInterno(idPedido);

        if (pedido.getStatus() != StatusPedido.CONFIRMADO) {
            throw new IllegalStateException(
                    "Pedido não está confirmado");
        }

        cancelarPedidoInterno(pedido);
    }

    private void cancelarPedidoInterno(Pedido pedido) {

        if (pedido.getStatus() == StatusPedido.CANCELADO) {
            throw new IllegalStateException(
                    "Pedido já está cancelado");
        }

        for (ItemPedido item : itensOrdenados(pedido)) {

            Long idProduto = item.getProduto().getId();
            int quantidade = item.getQuantidade();

            if (pedido.getStatus() == StatusPedido.CONFIRMADO) {

                estoqueService.adicionarEstoque(
                        idProduto, quantidade);

            } else {

                estoqueService.liberarReserva(
                        idProduto, quantidade);
            }
        }

        pedido.cancelarPedido();

        eventos.publishEvent(
                new PedidoCanceladoEvent(pedido.getId()));
    }

    private List<ItemPedido> itensOrdenados(Pedido pedido) {

        return pedido.getItens()
                .stream()
                .sorted(Comparator.comparing(
                        item -> item.getProduto().getId()))
                .toList();
    }

    @Scheduled(fixedDelay = 30_000)
    public void expirarPedidos() {

        expirarPedidos(LocalDateTime.now());
    }

    void expirarPedidos(LocalDateTime agora) {

        List<Long> ids = pedidoRepository.buscarIdsExpiraveis(
                List.of(
                        StatusPedido.PENDENTE,
                        StatusPedido.AGUARDANDO_PAGAMENTO
                ),
                agora.minusMinutes(15)
        );

        for (Long id : ids) {

            Pedido pedido = buscarPorIdInterno(id);

            if (pedido.reservaExpirada(agora)) {
                cancelarPedidoInterno(pedido);
            }
        }
    }

    public List<Pedido> listarPedidos() {

        expirarPedidos();

        return pedidoRepository.findAll();
    }

    public PedidoResponse cadastrar(PedidoRequest request) {

        return PedidoResponse.de(
                criarPedido(request.clienteId()));
    }

    public PedidoResponse consultarPorId(Long idPedido) {

        return PedidoResponse.de(buscarPorId(idPedido));
    }

    public List<PedidoResponse> listar() {

        return listarPedidos()
                .stream()
                .map(PedidoResponse::de)
                .toList();
    }

    public PedidoResponse adicionarItem(
            Long idPedido, ItemPedidoRequest request) {

        adicionarItem(
                idPedido,
                request.produtoId(),
                request.quantidade()
        );

        return PedidoResponse.de(buscarPorIdInterno(idPedido));
    }

    public PedidoResponse removerItemDoPedido(
            Long idPedido, Long idProduto) {

        removerItem(idPedido, idProduto);

        return PedidoResponse.de(buscarPorIdInterno(idPedido));
    }

    public PedidoResponse alterarQuantidadeItem(
            Long idPedido, Long idProduto, int quantidade) {

        alterarQuantidade(idPedido, idProduto, quantidade);

        return PedidoResponse.de(buscarPorIdInterno(idPedido));
    }

    public PedidoResponse finalizar(Long idPedido) {

        finalizarPedido(idPedido);

        return PedidoResponse.de(buscarPorIdInterno(idPedido));
    }

    public PedidoResponse cancelar(Long idPedido) {

        cancelarPedido(idPedido);

        return PedidoResponse.de(buscarPorIdInterno(idPedido));
    }
}