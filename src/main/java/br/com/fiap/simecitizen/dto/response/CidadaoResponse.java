package br.com.fiap.simecitizen.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class CidadaoResponse {
    private Long id;
    private String nome;
    private String email;
    private String telefone;
    private LocalDate dataNascimento;
    private Boolean recebeAlertas;
    private LocalDateTime dataCadastro;
    private Long regiaoId;
    private String regiaoNome;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public LocalDateTime getDataCadastro() { return dataCadastro; }
    public void setDataCadastro(LocalDateTime dataCadastro) { this.dataCadastro = dataCadastro; }
    public Long getRegiaoId() { return regiaoId; }
    public void setRegiaoId(Long regiaoId) { this.regiaoId = regiaoId; }
    public String getRegiaoNome() { return regiaoNome; }
    public void setRegiaoNome(String regiaoNome) { this.regiaoNome = regiaoNome; }
}
