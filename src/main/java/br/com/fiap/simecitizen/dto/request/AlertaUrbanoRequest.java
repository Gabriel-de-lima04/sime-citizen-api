package br.com.fiap.simecitizen.dto.request;

import br.com.fiap.simecitizen.enums.NivelAlerta;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

@Schema(description = "Dados para emitir/atualizar um alerta urbano")
public class AlertaUrbanoRequest {

    @Schema(example = "Alerta de alagamento no Jardim Pantanal")
    @NotBlank(message = "titulo é obrigatório")
    @Size(min = 5, max = 120, message = "titulo deve ter entre 5 e 120 caracteres")
    private String titulo;

    @Schema(example = "Evite a Rua Erva do Sereno. Procure locais altos e não atravesse áreas alagadas.")
    @NotBlank(message = "mensagem é obrigatória")
    @Size(min = 10, max = 1000, message = "mensagem deve ter entre 10 e 1000 caracteres")
    private String mensagem;

    @Schema(example = "ALERTA")
    @NotNull(message = "nivel é obrigatório (INFORMATIVO, ATENCAO, ALERTA, EMERGENCIA)")
    private NivelAlerta nivel;

    @Schema(example = "2026-12-31T23:00:00", description = "Opcional; deve ser posterior à emissão")
    private LocalDateTime dataExpiracao;

    @Schema(example = "true")
    private Boolean ativo;

    @Schema(example = "1", description = "ID do evento urbano que originou o alerta")
    @NotNull(message = "eventoId é obrigatório")
    @Positive(message = "eventoId deve ser positivo")
    private Long eventoId;

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getMensagem() { return mensagem; }
    public void setMensagem(String mensagem) { this.mensagem = mensagem; }
    public NivelAlerta getNivel() { return nivel; }
    public void setNivel(NivelAlerta nivel) { this.nivel = nivel; }
    public LocalDateTime getDataExpiracao() { return dataExpiracao; }
    public void setDataExpiracao(LocalDateTime dataExpiracao) { this.dataExpiracao = dataExpiracao; }
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
    public Long getEventoId() { return eventoId; }
    public void setEventoId(Long eventoId) { this.eventoId = eventoId; }
}
