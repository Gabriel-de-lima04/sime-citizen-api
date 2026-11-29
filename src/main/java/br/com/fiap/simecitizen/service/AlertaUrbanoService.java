package br.com.fiap.simecitizen.service;

import br.com.fiap.simecitizen.dto.request.AlertaUrbanoRequest;
import br.com.fiap.simecitizen.dto.response.AlertaUrbanoResponse;
import br.com.fiap.simecitizen.entity.AlertaUrbano;
import br.com.fiap.simecitizen.entity.EventoUrbano;
import br.com.fiap.simecitizen.enums.NivelAlerta;
import br.com.fiap.simecitizen.enums.StatusEvento;
import br.com.fiap.simecitizen.exception.RecursoNaoEncontradoException;
import br.com.fiap.simecitizen.exception.RegraNegocioException;
import br.com.fiap.simecitizen.repository.AlertaUrbanoRepository;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AlertaUrbanoService {

    /** Gravidade mínima do evento para permitir um alerta de EMERGENCIA. */
    private static final int GRAVIDADE_MINIMA_EMERGENCIA = 4;

    private final AlertaUrbanoRepository alertaRepository;
    private final EventoUrbanoService eventoService;
    private final ModelMapper mapper;

    public AlertaUrbanoService(AlertaUrbanoRepository alertaRepository, EventoUrbanoService eventoService,
                               ModelMapper mapper) {
        this.alertaRepository = alertaRepository;
        this.eventoService = eventoService;
        this.mapper = mapper;
    }

    @Transactional
    public AlertaUrbanoResponse criar(AlertaUrbanoRequest request) {
        EventoUrbano evento = eventoService.buscarEntidade(request.getEventoId());
        if (evento.getStatus() == StatusEvento.RESOLVIDO) {
            throw new RegraNegocioException("Não é possível emitir alerta para um evento já RESOLVIDO");
        }
        AlertaUrbano alerta = mapper.map(request, AlertaUrbano.class);
        alerta.setEvento(evento);
        alerta.setDataEmissao(LocalDateTime.now());
        if (alerta.getAtivo() == null) alerta.setAtivo(true);
        validar(alerta);
        return toResponse(alertaRepository.save(alerta));
    }

    /** Lista alertas; com ativos=true retorna apenas os alertas vigentes. */
    @Transactional(readOnly = true)
    public List<AlertaUrbanoResponse> listar(Boolean somenteAtivos) {
        List<AlertaUrbano> alertas = Boolean.TRUE.equals(somenteAtivos)
                ? alertaRepository.findByAtivoTrueOrderByDataEmissaoDesc()
                : alertaRepository.findAll(Sort.by(Sort.Direction.DESC, "dataEmissao"));
        return alertas.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AlertaUrbanoResponse buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    public AlertaUrbanoResponse atualizar(Long id, AlertaUrbanoRequest request) {
        AlertaUrbano alerta = buscarEntidade(id);
        Boolean ativoAnterior = alerta.getAtivo();
        mapper.map(request, alerta);
        alerta.setEvento(eventoService.buscarEntidade(request.getEventoId()));
        if (alerta.getAtivo() == null) alerta.setAtivo(ativoAnterior);
        if (Boolean.TRUE.equals(alerta.getAtivo()) && alerta.getEvento().getStatus() == StatusEvento.RESOLVIDO) {
            throw new RegraNegocioException("Alerta de evento RESOLVIDO não pode ficar ativo");
        }
        validar(alerta);
        return toResponse(alertaRepository.save(alerta));
    }

    @Transactional
    public void excluir(Long id) {
        alertaRepository.delete(buscarEntidade(id));
    }

    private AlertaUrbano buscarEntidade(Long id) {
        return alertaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Alerta urbano", id));
    }

    private void validar(AlertaUrbano alerta) {
        if (alerta.getDataExpiracao() != null && !alerta.getDataExpiracao().isAfter(alerta.getDataEmissao())) {
            throw new RegraNegocioException("dataExpiracao deve ser posterior à data de emissão do alerta");
        }
        if (alerta.getNivel() == NivelAlerta.EMERGENCIA
                && alerta.getEvento().getGravidade() < GRAVIDADE_MINIMA_EMERGENCIA) {
            throw new RegraNegocioException("Alerta de EMERGENCIA exige evento com gravidade "
                    + GRAVIDADE_MINIMA_EMERGENCIA + " ou superior");
        }
    }

    private AlertaUrbanoResponse toResponse(AlertaUrbano alerta) {
        return mapper.map(alerta, AlertaUrbanoResponse.class);
    }
}
