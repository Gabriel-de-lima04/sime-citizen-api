package br.com.fiap.simecitizen.exception;

/** Violação de regra de negócio nos dados enviados (HTTP 400). */
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
