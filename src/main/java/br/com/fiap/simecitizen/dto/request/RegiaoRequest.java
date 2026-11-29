package br.com.fiap.simecitizen.dto.request;

import br.com.fiap.simecitizen.enums.NivelRisco;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Schema(description = "Dados para criar/atualizar uma região monitorada")
public class RegiaoRequest {

    @Schema(example = "Jardim Pantanal")
    @NotBlank(message = "nome é obrigatório")
    @Size(max = 100, message = "nome deve ter no máximo 100 caracteres")
    private String nome;

    @Schema(example = "São Paulo")
    @NotBlank(message = "cidade é obrigatória")
    @Size(max = 100, message = "cidade deve ter no máximo 100 caracteres")
    private String cidade;

    @Schema(example = "SP")
    @NotBlank(message = "uf é obrigatória")
    @Pattern(regexp = "^[A-Za-z]{2}$", message = "uf deve ter exatamente 2 letras")
    private String uf;

    @Schema(example = "ALTO")
    @NotNull(message = "nivelRisco é obrigatório (BAIXO, MEDIO, ALTO, MUITO_ALTO)")
    private NivelRisco nivelRisco;

    @Schema(example = "45000")
    @PositiveOrZero(message = "populacaoEstimada não pode ser negativa")
    private Integer populacaoEstimada;

    @Schema(example = "3.75")
    @Positive(message = "areaKm2 deve ser positiva")
    @Digits(integer = 8, fraction = 2, message = "areaKm2 deve ter até 8 dígitos inteiros e 2 decimais")
    private BigDecimal areaKm2;

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }
    public String getUf() { return uf; }
    public void setUf(String uf) { this.uf = uf; }
    public NivelRisco getNivelRisco() { return nivelRisco; }
    public void setNivelRisco(NivelRisco nivelRisco) { this.nivelRisco = nivelRisco; }
    public Integer getPopulacaoEstimada() { return populacaoEstimada; }
    public void setPopulacaoEstimada(Integer populacaoEstimada) { this.populacaoEstimada = populacaoEstimada; }
    public BigDecimal getAreaKm2() { return areaKm2; }
    public void setAreaKm2(BigDecimal areaKm2) { this.areaKm2 = areaKm2; }
}
