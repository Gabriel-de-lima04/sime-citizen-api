package br.com.fiap.simecitizen.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.List;

/** Corpo padronizado de erro, sem stack trace nem detalhes internos. */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ApiErrorResponse {

    private LocalDateTime timestamp = LocalDateTime.now();
    private int status;
    private String erro;
    private String mensagem;
    private String caminho;
    private List<CampoInvalido> campos;

    public ApiErrorResponse(int status, String erro, String mensagem, String caminho, List<CampoInvalido> campos) {
        this.status = status;
        this.erro = erro;
        this.mensagem = mensagem;
        this.caminho = caminho;
        this.campos = campos;
    }

    public record CampoInvalido(String campo, String mensagem) { }

    public LocalDateTime getTimestamp() { return timestamp; }
    public int getStatus() { return status; }
    public String getErro() { return erro; }
    public String getMensagem() { return mensagem; }
    public String getCaminho() { return caminho; }
    public List<CampoInvalido> getCampos() { return campos; }
}
