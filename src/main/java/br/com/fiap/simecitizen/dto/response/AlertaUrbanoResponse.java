package br.com.fiap.simecitizen.dto.response;

import br.com.fiap.simecitizen.enums.NivelAlerta;

import java.time.LocalDateTime;

public class AlertaUrbanoResponse {
    private Long id;
    private String titulo;
    private String mensagem;
    private NivelAlerta nivel;
    private LocalDateTime dataEmissao;
    private LocalDateTime dataExpiracao;
    private Boolean ativo;
    private Long eventoId;
    private String eventoTipo;
    private String eventoRegiaoNome;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getMensagem() { return mensagem; }
    public void setMensagem(String mensagem) { this.mensagem = mensagem; }
    public NivelAlerta getNivel() { return nivel; }
    public void setNivel(NivelAlerta nivel) { this.nivel = nivel; }
    public LocalDateTime getDataEmissao() { return dataEmissao; }
    public void setDataEmissao(LocalDateTime dataEmissao) { this.dataEmissao = dataEmissao; }
    public LocalDateTime getDataExpiracao() { return dataExpiracao; }
    public void setDataExpiracao(LocalDateTime dataExpiracao) { this.dataExpiracao = dataExpiracao; }
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
    public Long getEventoId() { return eventoId; }
    public void setEventoId(Long eventoId) { this.eventoId = eventoId; }
    public String getEventoTipo() { return eventoTipo; }
    public void setEventoTipo(String eventoTipo) { this.eventoTipo = eventoTipo; }
    public String getEventoRegiaoNome() { return eventoRegiaoNome; }
    public void setEventoRegiaoNome(String eventoRegiaoNome) { this.eventoRegiaoNome = eventoRegiaoNome; }
}
