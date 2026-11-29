package br.com.fiap.simecitizen.service;

import br.com.fiap.simecitizen.dto.request.CidadaoRequest;
import br.com.fiap.simecitizen.dto.response.CidadaoResponse;
import br.com.fiap.simecitizen.entity.Cidadao;
import br.com.fiap.simecitizen.exception.ConflitoException;
import br.com.fiap.simecitizen.exception.RecursoNaoEncontradoException;
import br.com.fiap.simecitizen.repository.CidadaoRepository;
import br.com.fiap.simecitizen.repository.EventoUrbanoRepository;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CidadaoService {

    private final CidadaoRepository cidadaoRepository;
    private final EventoUrbanoRepository eventoRepository;
    private final RegiaoService regiaoService;
    private final ModelMapper mapper;

    public CidadaoService(CidadaoRepository cidadaoRepository, EventoUrbanoRepository eventoRepository,
                          RegiaoService regiaoService, ModelMapper mapper) {
        this.cidadaoRepository = cidadaoRepository;
        this.eventoRepository = eventoRepository;
        this.regiaoService = regiaoService;
        this.mapper = mapper;
    }

    @Transactional
    public CidadaoResponse criar(CidadaoRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        if (cidadaoRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflitoException("Já existe um cidadão cadastrado com o e-mail " + email);
        }
        Cidadao cidadao = mapper.map(request, Cidadao.class);
        cidadao.setEmail(email);
        cidadao.setRegiao(regiaoService.buscarEntidade(request.getRegiaoId()));
        if (cidadao.getRecebeAlertas() == null) cidadao.setRecebeAlertas(true);
        return toResponse(cidadaoRepository.save(cidadao));
    }

    @Transactional(readOnly = true)
    public List<CidadaoResponse> listar() {
        return cidadaoRepository.findAll(Sort.by("id")).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CidadaoResponse buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    public CidadaoResponse atualizar(Long id, CidadaoRequest request) {
        Cidadao cidadao = buscarEntidade(id);
        String email = request.getEmail().trim().toLowerCase();
        if (cidadaoRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ConflitoException("Já existe outro cidadão cadastrado com o e-mail " + email);
        }
        mapper.map(request, cidadao);
        cidadao.setEmail(email);
        cidadao.setRegiao(regiaoService.buscarEntidade(request.getRegiaoId()));
        if (cidadao.getRecebeAlertas() == null) cidadao.setRecebeAlertas(true);
        return toResponse(cidadaoRepository.save(cidadao));
    }

    @Transactional
    public void excluir(Long id) {
        Cidadao cidadao = buscarEntidade(id);
        // os eventos reportados continuam registrados (histórico da cidade), apenas sem reportante
        eventoRepository.desvincularReportante(id);
        cidadaoRepository.delete(cidadao);
    }

    @Transactional(readOnly = true)
    public Cidadao buscarEntidade(Long id) {
        return cidadaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cidadão", id));
    }

    private CidadaoResponse toResponse(Cidadao cidadao) {
        return mapper.map(cidadao, CidadaoResponse.class);
    }
}
