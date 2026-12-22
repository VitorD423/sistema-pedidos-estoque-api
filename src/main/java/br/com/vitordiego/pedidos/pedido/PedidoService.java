package br.com.vitordiego.pedidos.pedido;

import br.com.vitordiego.pedidos.cliente.Cliente;
import br.com.vitordiego.pedidos.cliente.ClienteService;
import br.com.vitordiego.pedidos.estoque.Estoque;
import br.com.vitordiego.pedidos.estoque.EstoqueService;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.time.LocalDateTime;

public class PedidoService {

    private final Map<Long, Pedido> pedidos = new HashMap<>();
    private final EstoqueService estoqueService;
    private final ClienteService clienteService;

    public PedidoService(EstoqueService estoqueService,
                         ClienteService clienteService) {

        if (estoqueService == null || clienteService == null) {
            throw new IllegalArgumentException(
                    "Os serviços são obrigatórios");
        }

        this.estoqueService = estoqueService;
        this.clienteService = clienteService;
    }

    public Pedido criarPedido(Long idCliente) {
        Cliente cliente = clienteService.buscarPorId(idCliente);

        Pedido pedido = new Pedido(cliente);

        pedidos.put(pedido.getId(), pedido);

        return pedido;
    }

    public Pedido buscarPorId(Long idPedido) {

        Pedido pedido = buscarPorIdInterno(idPedido);

        expirarPedidos();

        return pedido;
    }

    private Pedido buscarPorIdInterno(Long idPedido) {

        if (idPedido == null) {
            throw new IllegalArgumentException("ID é obrigatório");
        }

        Pedido pedido = pedidos.get(idPedido);

        if (pedido == null) {
            throw new IllegalStateException("Pedido não encontrado");
        }

        return pedido;
    }

    public void adicionarItem(Long idPedido, Long idProduto,
                              int quantidade) {

        Pedido pedido = buscarPorId(idPedido);

        if (pedido.getStatus() != StatusPedido.PENDENTE) {
            throw new IllegalStateException("Pedido não está pendente");
        }

        Estoque estoque = estoqueService.buscarPorId(idProduto);

        ItemPedido item = new ItemPedido(
                estoque.getProduto(), quantidade
        );

        estoqueService.reservar(idProduto, quantidade);

        try {
            pedido.adicionarItem(item);
        } catch (RuntimeException e) {
            estoqueService.liberarReserva(idProduto, quantidade);
            throw e;
        }
    }

    private ItemPedido buscarItem(Pedido pedido, Long idProduto) {

        if (idProduto == null) {
            throw new IllegalArgumentException("ID do produto é obrigatório");
        }

        return pedido.getItens()
                .stream()
                .filter(item -> item.getProduto().getId().equals(idProduto))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Item não encontrado no pedido"));
    }

    public void removerItem(Long idPedido, Long idProduto) {

        Pedido pedido = buscarPorId(idPedido);

        if (pedido.getStatus() != StatusPedido.PENDENTE) {
            throw new IllegalStateException("Pedido não está pendente");
        }

        ItemPedido item = buscarItem(pedido, idProduto);

        estoqueService.liberarReserva(idProduto, item.getQuantidade());

        pedido.removerItem(item);
    }

    public void alterarQuantidade(Long idPedido, Long idProduto,
                                  int novaQuantidade) {

        Pedido pedido = buscarPorId(idPedido);

        if (pedido.getStatus() != StatusPedido.PENDENTE) {
            throw new IllegalStateException("Pedido não está pendente");
        }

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
        Pedido pedido = buscarPorId(idPedido);
        pedido.finalizarPedido();
    }

    private void verificarReservas(Pedido pedido) {
        for (ItemPedido item : pedido.getItens()) {

            Estoque estoque = estoqueService.buscarPorId(
                    item.getProduto().getId());

            if (estoque.getQuantidadeReservada() < item.getQuantidade()) {
                throw new IllegalStateException(
                        "Quantidade reservada insuficiente");
            }
        }
    }

    public void confirmarPagamento(Long idPedido) {

        Pedido pedido = buscarPorId(idPedido);

        if (pedido.getStatus() != StatusPedido.AGUARDANDO_PAGAMENTO) {
            throw new IllegalStateException(
                    "Pedido não está aguardando pagamento");
        }

        verificarReservas(pedido);

        for (ItemPedido item : pedido.getItens()) {
            estoqueService.baixarEstoque(
                    item.getProduto().getId(),
                    item.getQuantidade()
            );
        }

        pedido.confirmarPagamento();
    }

    public void cancelarPedido(Long idPedido) {

        Pedido pedido = buscarPorIdInterno(idPedido);

        if (pedido.getStatus() == StatusPedido.CANCELADO) {
            throw new IllegalStateException("Pedido já está cancelado");
        }

        if (pedido.getStatus() == StatusPedido.CONFIRMADO) {

            for (ItemPedido item : pedido.getItens()) {
                estoqueService.adicionarEstoque(
                        item.getProduto().getId(),
                        item.getQuantidade()
                );
            }

        } else {

            verificarReservas(pedido);

            for (ItemPedido item : pedido.getItens()) {
                estoqueService.liberarReserva(
                        item.getProduto().getId(),
                        item.getQuantidade()
                );
            }
        }

        pedido.cancelarPedido();
    }

    public void expirarPedidos() {
        expirarPedidos(LocalDateTime.now());
    }

    void expirarPedidos(LocalDateTime agora) {

        for (Pedido pedido : pedidos.values()) {

            if (pedido.reservaExpirada(agora)) {
                cancelarPedido(pedido.getId());
            }
        }
    }

    public List<Pedido> listarPedidos() {
        expirarPedidos();
        return List.copyOf(pedidos.values());
    }
}