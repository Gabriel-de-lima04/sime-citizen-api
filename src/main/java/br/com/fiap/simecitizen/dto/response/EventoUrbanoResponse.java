package br.com.fiap.simecitizen.dto.response;

import br.com.fiap.simecitizen.enums.StatusEvento;
import br.com.fiap.simecitizen.enums.TipoEvento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class EventoUrbanoResponse {
    private Long id;
    private TipoEvento tipo;
    private String descricao;
    private Integer gravidade;
    private StatusEvento status;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private LocalDateTime dataOcorrencia;
    private Long regiaoId;
    private String regiaoNome;
    private Long reportanteId;
    private String reportanteNome;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public TipoEvento getTipo() { return tipo; }
    public void setTipo(TipoEvento tipo) { this.tipo = tipo; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public Integer getGravidade() { return gravidade; }
    public void setGravidade(Integer gravidade) { this.gravidade = gravidade; }
    public StatusEvento getStatus() { return status; }
    public void setStatus(StatusEvento status) { this.status = status; }
    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
    public LocalDateTime getDataOcorrencia() { return dataOcorrencia; }
    public void setDataOcorrencia(LocalDateTime dataOcorrencia) { this.dataOcorrencia = dataOcorrencia; }
    public Long getRegiaoId() { return regiaoId; }
    public void setRegiaoId(Long regiaoId) { this.regiaoId = regiaoId; }
    public String getRegiaoNome() { return regiaoNome; }
    public void setRegiaoNome(String regiaoNome) { this.regiaoNome = regiaoNome; }
    public Long getReportanteId() { return reportanteId; }
    public void setReportanteId(Long reportanteId) { this.reportanteId = reportanteId; }
    public String getReportanteNome() { return reportanteNome; }
    public void setReportanteNome(String reportanteNome) { this.reportanteNome = reportanteNome; }
}
