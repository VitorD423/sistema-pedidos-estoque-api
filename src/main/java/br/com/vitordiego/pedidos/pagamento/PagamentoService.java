package br.com.vitordiego.pedidos.pagamento;

import br.com.vitordiego.pedidos.pedido.Pedido;
import br.com.vitordiego.pedidos.pedido.PedidoService;
import br.com.vitordiego.pedidos.pedido.StatusPedido;

import java.util.HashMap;
import java.util.Map;

public class PagamentoService {

    private final Map<Long, Pagamento> pagamentos = new HashMap<>();
    private final PedidoService pedidoService;

    public PagamentoService(PedidoService pedidoService) {

        if (pedidoService == null) {
            throw new IllegalArgumentException(
                    "PedidoService é obrigatório");
        }

        this.pedidoService = pedidoService;
    }

    public Pagamento criarPagamento(Long idPedido,
                                    FormaPagamento formaPagamento) {

        Pedido pedido = pedidoService.buscarPorId(idPedido);

        boolean existePagamento = pagamentos.values()
                .stream()
                .anyMatch(pagamento ->
                        pagamento.getIdPedido() == pedido.getId()
                                && (pagamento.getStatus() == StatusPagamento.PENDENTE
                                || pagamento.getStatus() == StatusPagamento.APROVADO));

        if (existePagamento) {
            throw new IllegalStateException(
                    "Pedido já possui um pagamento pendente ou aprovado");
        }

        Pagamento pagamento = new Pagamento(pedido, formaPagamento);

        pagamentos.put(pagamento.getId(), pagamento);

        return pagamento;
    }

    public Pagamento buscarPorId(Long idPagamento) {

        if (idPagamento == null) {
            throw new IllegalArgumentException("ID é obrigatório");
        }

        Pagamento pagamento = pagamentos.get(idPagamento);

        if (pagamento == null) {
            throw new IllegalStateException("Pagamento não encontrado");
        }

        sincronizarPagamento(pagamento);

        return pagamento;
    }

    public void aprovarPagamento(Long idPagamento) {

        Pagamento pagamento = buscarPorId(idPagamento);

        if (pagamento.getStatus() != StatusPagamento.PENDENTE) {
            throw new IllegalStateException("Pagamento não está pendente");
        }

        pedidoService.confirmarPagamento(pagamento.getIdPedido());

        pagamento.aprovar();
    }

    public void recusarPagamento(Long idPagamento) {

        Pagamento pagamento = buscarPorId(idPagamento);

        pagamento.recusar();
    }

    public void reembolsarPagamento(Long idPagamento) {

        Pagamento pagamento = buscarPorId(idPagamento);

        if (pagamento.getStatus() != StatusPagamento.APROVADO) {
            throw new IllegalStateException("Pagamento não está aprovado");
        }

        Pedido pedido = pedidoService.buscarPorId(pagamento.getIdPedido());

        if (pedido.getStatus() != StatusPedido.CANCELADO) {
            pedidoService.cancelarPedido(pedido.getId());
        }

        pagamento.reembolsar();
    }

    private void sincronizarPagamento(Pagamento pagamento) {

        if (pagamento.getStatus() == StatusPagamento.PENDENTE) {

            Pedido pedido = pedidoService.buscarPorId(
                    pagamento.getIdPedido());

            if (pedido.getStatus() == StatusPedido.CANCELADO) {
                pagamento.cancelar();
            }
        }
    }
}