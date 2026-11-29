package br.com.fiap.simecitizen.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

@Schema(description = "Dados para criar/atualizar um cidadão")
public class CidadaoRequest {

    @Schema(example = "Maria Souza")
    @NotBlank(message = "nome é obrigatório")
    @Size(min = 3, max = 120, message = "nome deve ter entre 3 e 120 caracteres")
    private String nome;

    @Schema(example = "maria.souza@email.com")
    @NotBlank(message = "email é obrigatório")
    @Email(message = "email inválido")
    @Size(max = 150, message = "email deve ter no máximo 150 caracteres")
    private String email;

    @Schema(example = "(11) 98888-7777")
    @Pattern(regexp = "^[0-9()+\\-\\s]{8,20}$", message = "telefone inválido")
    private String telefone;

    @Schema(example = "1995-04-12")
    @Past(message = "dataNascimento deve estar no passado")
    private LocalDate dataNascimento;

    @Schema(example = "true")
    private Boolean recebeAlertas;

    @Schema(example = "1", description = "ID da região onde o cidadão mora")
    @NotNull(message = "regiaoId é obrigatório")
    @Positive(message = "regiaoId deve ser positivo")
    private Long regiaoId;

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public LocalDate getDataNascimento() { return dataNascimento; }
    public void setDataNascimento(LocalDate dataNascimento) { this.dataNascimento = dataNascimento; }
    public Boolean getRecebeAlertas() { return recebeAlertas; }
    public void setRecebeAlertas(Boolean recebeAlertas) { this.recebeAlertas = recebeAlertas; }
    public Long getRegiaoId() { return regiaoId; }
    public void setRegiaoId(Long regiaoId) { this.regiaoId = regiaoId; }
}
