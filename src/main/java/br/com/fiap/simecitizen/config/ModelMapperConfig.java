package br.com.fiap.simecitizen.config;

import br.com.fiap.simecitizen.dto.request.AlertaUrbanoRequest;
import br.com.fiap.simecitizen.dto.request.CidadaoRequest;
import br.com.fiap.simecitizen.dto.request.EventoUrbanoRequest;
import br.com.fiap.simecitizen.dto.request.RegiaoRequest;
import br.com.fiap.simecitizen.entity.AlertaUrbano;
import br.com.fiap.simecitizen.entity.Cidadao;
import br.com.fiap.simecitizen.entity.EventoUrbano;
import br.com.fiap.simecitizen.entity.Regiao;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração do ModelMapper.
 * <p>
 * Request DTO -> Entity: apenas os campos simples são copiados; id e relacionamentos são resolvidos na
 * camada Service (buscando a entidade relacionada no Repository e validando sua existência).
 * Entity -> Response DTO: campos achatados (regiaoId, regiaoNome...) são preenchidos pela convenção do ModelMapper.
 */
@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();
        mapper.getConfiguration()
                .setMatchingStrategy(MatchingStrategies.STANDARD)
                .setAmbiguityIgnored(true);

        // emptyTypeMap = sem mapeamento implícito: cada campo é declarado explicitamente,
        // garantindo que "regiaoId", "eventoId" etc. NUNCA sejam copiados para regiao.id / evento.id.
        mapper.emptyTypeMap(RegiaoRequest.class, Regiao.class)
                .addMappings(m -> {
                    m.map(RegiaoRequest::getNome, Regiao::setNome);
                    m.map(RegiaoRequest::getCidade, Regiao::setCidade);
                    m.map(RegiaoRequest::getUf, Regiao::setUf);
                    m.map(RegiaoRequest::getNivelRisco, Regiao::setNivelRisco);
                    m.map(RegiaoRequest::getPopulacaoEstimada, Regiao::setPopulacaoEstimada);
                    m.map(RegiaoRequest::getAreaKm2, Regiao::setAreaKm2);
                });

        mapper.emptyTypeMap(CidadaoRequest.class, Cidadao.class)
                .addMappings(m -> {
                    m.map(CidadaoRequest::getNome, Cidadao::setNome);
                    m.map(CidadaoRequest::getEmail, Cidadao::setEmail);
                    m.map(CidadaoRequest::getTelefone, Cidadao::setTelefone);
                    m.map(CidadaoRequest::getDataNascimento, Cidadao::setDataNascimento);
                    m.map(CidadaoRequest::getRecebeAlertas, Cidadao::setRecebeAlertas);
                });

        mapper.emptyTypeMap(EventoUrbanoRequest.class, EventoUrbano.class)
                .addMappings(m -> {
                    m.map(EventoUrbanoRequest::getTipo, EventoUrbano::setTipo);
                    m.map(EventoUrbanoRequest::getDescricao, EventoUrbano::setDescricao);
                    m.map(EventoUrbanoRequest::getGravidade, EventoUrbano::setGravidade);
                    m.map(EventoUrbanoRequest::getStatus, EventoUrbano::setStatus);
                    m.map(EventoUrbanoRequest::getLatitude, EventoUrbano::setLatitude);
                    m.map(EventoUrbanoRequest::getLongitude, EventoUrbano::setLongitude);
                    m.map(EventoUrbanoRequest::getDataOcorrencia, EventoUrbano::setDataOcorrencia);
                });

        mapper.emptyTypeMap(AlertaUrbanoRequest.class, AlertaUrbano.class)
                .addMappings(m -> {
                    m.map(AlertaUrbanoRequest::getTitulo, AlertaUrbano::setTitulo);
                    m.map(AlertaUrbanoRequest::getMensagem, AlertaUrbano::setMensagem);
                    m.map(AlertaUrbanoRequest::getNivel, AlertaUrbano::setNivel);
                    m.map(AlertaUrbanoRequest::getDataExpiracao, AlertaUrbano::setDataExpiracao);
                    m.map(AlertaUrbanoRequest::getAtivo, AlertaUrbano::setAtivo);
                });

        return mapper;
    }
}
