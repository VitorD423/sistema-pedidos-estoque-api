package br.com.vitordiego.pedidos.pagamento;

import br.com.vitordiego.pedidos.pedido.Pedido;
import br.com.vitordiego.pedidos.pedido.PedidoService;
import br.com.vitordiego.pedidos.pedido.StatusPedido;
import br.com.vitordiego.pedidos.pedido.PedidoCanceladoEvent;
import br.com.vitordiego.pedidos.excecao.RecursoNaoEncontradoException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.context.event.EventListener;

import java.util.List;

@Service
@Transactional
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final PedidoService pedidoService;

    public PagamentoService(
            PagamentoRepository pagamentoRepository,
            PedidoService pedidoService) {

        this.pagamentoRepository = pagamentoRepository;
        this.pedidoService = pedidoService;
    }

    public Pagamento criarPagamento(
            Long idPedido, FormaPagamento formaPagamento) {

        Pedido pedido = pedidoService
                .buscarParaPagamento(idPedido);

        boolean existePagamento =
                pagamentoRepository.existsByPedido_IdAndStatusIn(
                        idPedido,
                        List.of(
                                StatusPagamento.PENDENTE,
                                StatusPagamento.APROVADO
                        )
                );

        if (existePagamento) {
            throw new IllegalStateException(
                    "Pedido já possui um pagamento pendente ou aprovado");
        }

        Pagamento pagamento = new Pagamento(
                pedido, formaPagamento);

        return pagamentoRepository.save(pagamento);
    }

    private Long buscarIdPedido(Long idPagamento) {

        if (idPagamento == null) {
            throw new IllegalArgumentException(
                    "ID é obrigatório");
        }

        return pagamentoRepository.buscarIdPedido(idPagamento)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Pagamento não encontrado"));
    }

    private Pagamento buscarPagamentoInterno(Long idPagamento) {

        return pagamentoRepository.findById(idPagamento)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Pagamento não encontrado"));
    }

    public Pagamento buscarPorId(Long idPagamento) {

        Long idPedido = buscarIdPedido(idPagamento);

        Pedido pedido = pedidoService.buscarPorId(idPedido);

        Pagamento pagamento =
                buscarPagamentoInterno(idPagamento);

        if (pedido.getStatus() == StatusPedido.CANCELADO
                && pagamento.getStatus() == StatusPagamento.PENDENTE) {

            pagamento.cancelar();
        }

        return pagamento;
    }

    private Pagamento buscarParaOperacao(Long idPagamento) {

        Long idPedido = buscarIdPedido(idPagamento);

        pedidoService.buscarParaPagamento(idPedido);

        return buscarPagamentoInterno(idPagamento);
    }

    public void aprovarPagamento(Long idPagamento) {

        Pagamento pagamento = buscarParaOperacao(idPagamento);

        if (pagamento.getStatus() != StatusPagamento.PENDENTE) {
            throw new IllegalStateException(
                    "Pagamento não está pendente");
        }

        pedidoService.confirmarPagamento(
                pagamento.getIdPedido());

        pagamento.aprovar();
    }

    public void recusarPagamento(Long idPagamento) {

        Pagamento pagamento = buscarParaOperacao(idPagamento);

        pagamento.recusar();
    }

    public void reembolsarPagamento(Long idPagamento) {

        Pagamento pagamento = buscarParaOperacao(idPagamento);

        if (pagamento.getStatus() != StatusPagamento.APROVADO) {
            throw new IllegalStateException(
                    "Pagamento não está aprovado");
        }

        pedidoService.cancelarPedidoPorReembolso(
                pagamento.getIdPedido());

        pagamento.reembolsar();
    }

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void aoCancelarPedido(PedidoCanceladoEvent evento) {

        List<Pagamento> pagamentos =
                pagamentoRepository.findAllByPedido_IdAndStatus(
                        evento.pedidoId(),
                        StatusPagamento.PENDENTE
                );

        for (Pagamento pagamento : pagamentos) {

            pagamento.cancelar();
        }
    }

    public PagamentoResponse cadastrar(PagamentoRequest request) {

        return PagamentoResponse.de(
                criarPagamento(
                        request.pedidoId(),
                        request.formaPagamento()
                )
        );
    }

    public PagamentoResponse consultarPorId(Long idPagamento) {

        return PagamentoResponse.de(
                buscarPorId(idPagamento));
    }

    public List<PagamentoResponse> listarPorPedido(Long idPedido) {

        pedidoService.buscarPorId(idPedido);

        return pagamentoRepository
                .findAllByPedido_IdOrderByIdAsc(idPedido)
                .stream()
                .map(PagamentoResponse::de)
                .toList();
    }

    public PagamentoResponse aprovar(Long idPagamento) {

        aprovarPagamento(idPagamento);

        return PagamentoResponse.de(
                buscarPagamentoInterno(idPagamento));
    }

    public PagamentoResponse recusar(Long idPagamento) {

        recusarPagamento(idPagamento);

        return PagamentoResponse.de(
                buscarPagamentoInterno(idPagamento));
    }

    public PagamentoResponse reembolsar(Long idPagamento) {

        reembolsarPagamento(idPagamento);

        return PagamentoResponse.de(
                buscarPagamentoInterno(idPagamento));
    }
}