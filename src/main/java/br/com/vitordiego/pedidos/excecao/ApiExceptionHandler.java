package br.com.vitordiego.pedidos.excecao;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.DataIntegrityViolationException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail tratarArgumentoInvalido(
            IllegalArgumentException e) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, e.getMessage());

        problema.setTitle("Dados inválidos");

        return problema;
    }

    @ExceptionHandler(IllegalStateException.class)
    public ProblemDetail tratarEstadoInvalido(
            IllegalStateException e) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, e.getMessage());

        problema.setTitle("Conflito de regra de negócio");

        return problema;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail tratarJsonInvalido(
            HttpMessageNotReadableException e) {

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Corpo da requisição inválido");
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ProblemDetail tratarConcorrencia(
            OptimisticLockingFailureException e) {

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                "Registro alterado por outra operação. Tente novamente.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail tratarIntegridade(
            DataIntegrityViolationException e) {

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                "Os dados violam uma restrição do banco de dados");
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ProblemDetail tratarRecursoNaoEncontrado(
            RecursoNaoEncontradoException e) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, e.getMessage());

        problema.setTitle("Recurso não encontrado");

        return problema;
    }
}