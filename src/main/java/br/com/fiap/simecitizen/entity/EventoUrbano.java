package br.com.fiap.simecitizen.entity;

import br.com.fiap.simecitizen.enums.StatusEvento;
import br.com.fiap.simecitizen.enums.TipoEvento;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Ocorrência urbana (alagamento, deslizamento etc.) registrada em uma região, opcionalmente reportada por um cidadão. */
@Entity
@Table(name = "eventos_urbanos")
public class EventoUrbano {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_evento")
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 30)
    private TipoEvento tipo;

    @Column(name = "descricao", nullable = false, length = 500)
    private String descricao;

    /** Gravidade de 1 (baixa) a 5 (crítica). */
    @Column(name = "gravidade", nullable = false)
    private Integer gravidade;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusEvento status;

    @Column(name = "latitude", precision = 9, scale = 6)
    private BigDecimal latitude;

    @Column(name = "longitude", precision = 9, scale = 6)
    private BigDecimal longitude;

    @Column(name = "data_ocorrencia", nullable = false)
    private LocalDateTime dataOcorrencia;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_regiao", nullable = false)
    private Regiao regiao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cidadao_reportante")
    private Cidadao reportante;

    @OneToMany(mappedBy = "evento")
    private List<AlertaUrbano> alertas = new ArrayList<>();

    @PrePersist
    void prePersist() {
        if (status == null) status = StatusEvento.ABERTO;
        if (dataOcorrencia == null) dataOcorrencia = LocalDateTime.now();
    }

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
    public Regiao getRegiao() { return regiao; }
    public void setRegiao(Regiao regiao) { this.regiao = regiao; }
    public Cidadao getReportante() { return reportante; }
    public void setReportante(Cidadao reportante) { this.reportante = reportante; }
    public List<AlertaUrbano> getAlertas() { return alertas; }
}
