package br.com.fiap.simecitizen.dto.request;

import br.com.fiap.simecitizen.enums.StatusEvento;
import br.com.fiap.simecitizen.enums.TipoEvento;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Dados para registrar/atualizar um evento urbano")
public class EventoUrbanoRequest {

    @Schema(example = "ALAGAMENTO")
    @NotNull(message = "tipo é obrigatório")
    private TipoEvento tipo;

    @Schema(example = "Rua alagada com água na altura do joelho, carros ilhados")
    @NotBlank(message = "descricao é obrigatória")
    @Size(min = 10, max = 500, message = "descricao deve ter entre 10 e 500 caracteres")
    private String descricao;

    @Schema(example = "4", description = "1 (baixa) a 5 (crítica)")
    @NotNull(message = "gravidade é obrigatória")
    @Min(value = 1, message = "gravidade mínima é 1")
    @Max(value = 5, message = "gravidade máxima é 5")
    private Integer gravidade;

    @Schema(example = "ABERTO", description = "Se omitido, o evento é criado como ABERTO")
    private StatusEvento status;

    @Schema(example = "-23.497500")
    @DecimalMin(value = "-90.0", message = "latitude inválida")
    @DecimalMax(value = "90.0", message = "latitude inválida")
    private BigDecimal latitude;

    @Schema(example = "-46.436100")
    @DecimalMin(value = "-180.0", message = "longitude inválida")
    @DecimalMax(value = "180.0", message = "longitude inválida")
    private BigDecimal longitude;

    @Schema(example = "2026-11-20T14:30:00", description = "Se omitida, usa a data/hora atual")
    @PastOrPresent(message = "dataOcorrencia não pode estar no futuro")
    private LocalDateTime dataOcorrencia;

    @Schema(example = "1")
    @NotNull(message = "regiaoId é obrigatório")
    @Positive(message = "regiaoId deve ser positivo")
    private Long regiaoId;

    @Schema(example = "1", description = "Opcional: cidadão que reportou o evento")
    @Positive(message = "reportanteId deve ser positivo")
    private Long reportanteId;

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
    public Long getReportanteId() { return reportanteId; }
    public void setReportanteId(Long reportanteId) { this.reportanteId = reportanteId; }
}
