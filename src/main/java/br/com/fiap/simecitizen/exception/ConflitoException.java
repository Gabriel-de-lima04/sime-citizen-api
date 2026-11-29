package br.com.fiap.simecitizen.exception;

/** Operação conflita com o estado atual dos dados, ex.: e-mail duplicado ou exclusão com dependentes (HTTP 409). */
public class ConflitoException extends RuntimeException {
    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
