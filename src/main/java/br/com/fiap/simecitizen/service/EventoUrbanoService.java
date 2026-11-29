package br.com.fiap.simecitizen.service;

import br.com.fiap.simecitizen.dto.request.EventoUrbanoRequest;
import br.com.fiap.simecitizen.dto.response.EventoUrbanoResponse;
import br.com.fiap.simecitizen.entity.EventoUrbano;
import br.com.fiap.simecitizen.enums.StatusEvento;
import br.com.fiap.simecitizen.exception.ConflitoException;
import br.com.fiap.simecitizen.exception.RecursoNaoEncontradoException;
import br.com.fiap.simecitizen.exception.RegraNegocioException;
import br.com.fiap.simecitizen.repository.AlertaUrbanoRepository;
import br.com.fiap.simecitizen.repository.EventoUrbanoRepository;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventoUrbanoService {

    private final EventoUrbanoRepository eventoRepository;
    private final AlertaUrbanoRepository alertaRepository;
    private final RegiaoService regiaoService;
    private final CidadaoService cidadaoService;
    private final ModelMapper mapper;

    public EventoUrbanoService(EventoUrbanoRepository eventoRepository, AlertaUrbanoRepository alertaRepository,
                               RegiaoService regiaoService, CidadaoService cidadaoService, ModelMapper mapper) {
        this.eventoRepository = eventoRepository;
        this.alertaRepository = alertaRepository;
        this.regiaoService = regiaoService;
        this.cidadaoService = cidadaoService;
        this.mapper = mapper;
    }

    @Transactional
    public EventoUrbanoResponse criar(EventoUrbanoRequest request) {
        if (request.getStatus() == StatusEvento.RESOLVIDO) {
            throw new RegraNegocioException("Um evento não pode ser registrado já como RESOLVIDO");
        }
        EventoUrbano evento = mapper.map(request, EventoUrbano.class);
        preencherRelacionamentos(evento, request);
        if (evento.getStatus() == null) evento.setStatus(StatusEvento.ABERTO);
        if (evento.getDataOcorrencia() == null) evento.setDataOcorrencia(LocalDateTime.now());
        return toResponse(eventoRepository.save(evento));
    }

    /** Lista eventos; filtros opcionais por região e/ou status. */
    @Transactional(readOnly = true)
    public List<EventoUrbanoResponse> listar(Long regiaoId, StatusEvento status) {
        return eventoRepository.findAll(Sort.by(Sort.Direction.DESC, "dataOcorrencia")).stream()
                .filter(e -> regiaoId == null || e.getRegiao().getId().equals(regiaoId))
                .filter(e -> status == null || e.getStatus() == status)
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EventoUrbanoResponse buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    public EventoUrbanoResponse atualizar(Long id, EventoUrbanoRequest request) {
        EventoUrbano evento = buscarEntidade(id);
        StatusEvento statusAnterior = evento.getStatus();
        LocalDateTime dataAnterior = evento.getDataOcorrencia();

        mapper.map(request, evento);
        preencherRelacionamentos(evento, request);
        if (evento.getStatus() == null) evento.setStatus(statusAnterior);
        if (evento.getDataOcorrencia() == null) evento.setDataOcorrencia(dataAnterior);

        if (statusAnterior == StatusEvento.RESOLVIDO && evento.getStatus() != StatusEvento.RESOLVIDO) {
            throw new RegraNegocioException("Evento RESOLVIDO não pode ser reaberto; registre um novo evento");
        }
        // regra de negócio: ao resolver o evento, todos os seus alertas são desativados
        if (evento.getStatus() == StatusEvento.RESOLVIDO) {
            evento.getAlertas().forEach(a -> a.setAtivo(false));
        }
        return toResponse(eventoRepository.save(evento));
    }

    @Transactional
    public void excluir(Long id) {
        EventoUrbano evento = buscarEntidade(id);
        if (alertaRepository.existsByEventoId(id)) {
            throw new ConflitoException("Evento possui alertas emitidos e não pode ser excluído");
        }
        eventoRepository.delete(evento);
    }

    @Transactional(readOnly = true)
    public EventoUrbano buscarEntidade(Long id) {
        return eventoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento urbano", id));
    }

    private void preencherRelacionamentos(EventoUrbano evento, EventoUrbanoRequest request) {
        evento.setRegiao(regiaoService.buscarEntidade(request.getRegiaoId()));
        evento.setReportante(request.getReportanteId() == null
                ? null
                : cidadaoService.buscarEntidade(request.getReportanteId()));
    }

    private EventoUrbanoResponse toResponse(EventoUrbano evento) {
        return mapper.map(evento, EventoUrbanoResponse.class);
    }
}
