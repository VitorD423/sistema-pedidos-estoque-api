package br.com.vitordiego.pedidos.excecao;

public class RecursoNaoEncontradoException
        extends IllegalStateException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}