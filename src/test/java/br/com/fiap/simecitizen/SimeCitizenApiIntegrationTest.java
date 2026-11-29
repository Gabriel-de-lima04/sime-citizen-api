package br.com.fiap.simecitizen;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SimeCitizenApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    private long criar(String url, String body) throws Exception {
        MvcResult r = mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn();
        JsonNode node = json.readTree(r.getResponse().getContentAsString());
        return node.get("id").asLong();
    }

    @Test
    void fluxoCompletoCrudEStatusHttp() throws Exception {
        // ---------- Região ----------
        long regiaoId = criar("/api/v1/regioes", """
                {"nome":"Jardim Pantanal","cidade":"São Paulo","uf":"sp","nivelRisco":"ALTO",
                 "populacaoEstimada":45000,"areaKm2":3.75}""");

        mvc.perform(get("/api/v1/regioes/" + regiaoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uf").value("SP"))
                .andExpect(jsonPath("$.dataCadastro").exists());

        // duplicada -> 409
        mvc.perform(post("/api/v1/regioes").contentType(MediaType.APPLICATION_JSON).content("""
                {"nome":"jardim pantanal","cidade":"são paulo","uf":"SP","nivelRisco":"ALTO"}"""))
                .andExpect(status().isConflict());

        // inválida -> 400 com lista de campos
        mvc.perform(post("/api/v1/regioes").contentType(MediaType.APPLICATION_JSON).content("""
                {"nome":"","uf":"SPX"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos", hasSize(greaterThanOrEqualTo(3))))
                .andExpect(jsonPath("$.trace").doesNotExist());

        // ---------- Cidadão ----------
        long cidadaoId = criar("/api/v1/cidadaos", """
                {"nome":"Maria Souza","email":"Maria@Email.com","telefone":"(11) 98888-7777",
                 "dataNascimento":"1995-04-12","regiaoId":%d}""".formatted(regiaoId));

        mvc.perform(get("/api/v1/cidadaos/" + cidadaoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("maria@email.com"))
                .andExpect(jsonPath("$.regiaoId").value(regiaoId))
                .andExpect(jsonPath("$.regiaoNome").value("Jardim Pantanal"))
                .andExpect(jsonPath("$.recebeAlertas").value(true));

        // e-mail duplicado -> 409 ; região inexistente -> 404
        mvc.perform(post("/api/v1/cidadaos").contentType(MediaType.APPLICATION_JSON).content("""
                {"nome":"Outra Maria","email":"maria@email.com","regiaoId":%d}""".formatted(regiaoId)))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/v1/cidadaos").contentType(MediaType.APPLICATION_JSON).content("""
                {"nome":"João Lima","email":"joao@email.com","regiaoId":9999}"""))
                .andExpect(status().isNotFound());

        // ---------- Evento ----------
        long eventoId = criar("/api/v1/eventos-urbanos", """
                {"tipo":"ALAGAMENTO","descricao":"Rua alagada, carros ilhados","gravidade":4,
                 "latitude":-23.4975,"longitude":-46.4361,"regiaoId":%d,"reportanteId":%d}"""
                .formatted(regiaoId, cidadaoId));

        mvc.perform(get("/api/v1/eventos-urbanos/" + eventoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ABERTO"))
                .andExpect(jsonPath("$.reportanteNome").value("Maria Souza"))
                .andExpect(jsonPath("$.regiaoNome").value("Jardim Pantanal"));

        mvc.perform(get("/api/v1/eventos-urbanos").param("status", "ABERTO").param("regiaoId", "" + regiaoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // enum inválido -> 400
        mvc.perform(post("/api/v1/eventos-urbanos").contentType(MediaType.APPLICATION_JSON).content("""
                {"tipo":"TSUNAMI","descricao":"descrição qualquer","gravidade":2,"regiaoId":%d}""".formatted(regiaoId)))
                .andExpect(status().isBadRequest());

        // ---------- Alerta ----------
        long alertaId = criar("/api/v1/alertas-urbanos", """
                {"titulo":"Alagamento no Jardim Pantanal","mensagem":"Evite a região e procure locais altos.",
                 "nivel":"EMERGENCIA","dataExpiracao":"2099-01-01T00:00:00","eventoId":%d}""".formatted(eventoId));

        mvc.perform(get("/api/v1/alertas-urbanos/" + alertaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(true))
                .andExpect(jsonPath("$.eventoId").value(eventoId))
                .andExpect(jsonPath("$.eventoTipo").value("ALAGAMENTO"))
                .andExpect(jsonPath("$.eventoRegiaoNome").value("Jardim Pantanal"));

        // excluir evento com alerta -> 409 ; excluir região com vínculos -> 409
        mvc.perform(delete("/api/v1/eventos-urbanos/" + eventoId)).andExpect(status().isConflict());
        mvc.perform(delete("/api/v1/regioes/" + regiaoId)).andExpect(status().isConflict());

        // resolver o evento desativa os alertas
        mvc.perform(put("/api/v1/eventos-urbanos/" + eventoId).contentType(MediaType.APPLICATION_JSON).content("""
                {"tipo":"ALAGAMENTO","descricao":"Água baixou, via liberada","gravidade":4,"status":"RESOLVIDO",
                 "regiaoId":%d,"reportanteId":%d}""".formatted(regiaoId, cidadaoId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVIDO"));
        mvc.perform(get("/api/v1/alertas-urbanos").param("ativos", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // novo alerta para evento resolvido -> 400
        mvc.perform(post("/api/v1/alertas-urbanos").contentType(MediaType.APPLICATION_JSON).content("""
                {"titulo":"Outro alerta","mensagem":"Mensagem de teste do alerta","nivel":"ATENCAO","eventoId":%d}"""
                .formatted(eventoId)))
                .andExpect(status().isBadRequest());

        // PUT cidadão -> 200 (região/relacionamento não é corrompido pelo mapeamento)
        mvc.perform(put("/api/v1/cidadaos/" + cidadaoId).contentType(MediaType.APPLICATION_JSON).content("""
                {"nome":"Maria Souza Lima","email":"maria@email.com","recebeAlertas":false,"regiaoId":%d}"""
                .formatted(regiaoId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Maria Souza Lima"))
                .andExpect(jsonPath("$.recebeAlertas").value(false));
        mvc.perform(get("/api/v1/regioes/" + regiaoId))
                .andExpect(jsonPath("$.id").value(regiaoId))
                .andExpect(jsonPath("$.nome").value("Jardim Pantanal"));

        // DELETE em cascata controlada -> 204
        mvc.perform(delete("/api/v1/alertas-urbanos/" + alertaId)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/v1/eventos-urbanos/" + eventoId)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/v1/cidadaos/" + cidadaoId)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/v1/regioes/" + regiaoId)).andExpect(status().isNoContent());

        // inexistentes -> 404 ; id não numérico -> 400
        mvc.perform(get("/api/v1/regioes/" + regiaoId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value(containsString("não encontrad")));
        mvc.perform(delete("/api/v1/cidadaos/" + cidadaoId)).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/regioes/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void raizRedirecionaParaSwagger() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/swagger-ui/index.html"));
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/regioes']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/alertas-urbanos/{id}']").exists());
    }
}
