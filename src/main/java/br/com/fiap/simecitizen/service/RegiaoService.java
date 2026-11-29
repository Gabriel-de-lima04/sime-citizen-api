package br.com.fiap.simecitizen.service;

import br.com.fiap.simecitizen.dto.request.RegiaoRequest;
import br.com.fiap.simecitizen.dto.response.RegiaoResponse;
import br.com.fiap.simecitizen.entity.Regiao;
import br.com.fiap.simecitizen.exception.ConflitoException;
import br.com.fiap.simecitizen.exception.RecursoNaoEncontradoException;
import br.com.fiap.simecitizen.repository.CidadaoRepository;
import br.com.fiap.simecitizen.repository.EventoUrbanoRepository;
import br.com.fiap.simecitizen.repository.RegiaoRepository;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RegiaoService {

    private final RegiaoRepository regiaoRepository;
    private final CidadaoRepository cidadaoRepository;
    private final EventoUrbanoRepository eventoRepository;
    private final ModelMapper mapper;

    public RegiaoService(RegiaoRepository regiaoRepository, CidadaoRepository cidadaoRepository,
                         EventoUrbanoRepository eventoRepository, ModelMapper mapper) {
        this.regiaoRepository = regiaoRepository;
        this.cidadaoRepository = cidadaoRepository;
        this.eventoRepository = eventoRepository;
        this.mapper = mapper;
    }

    @Transactional
    public RegiaoResponse criar(RegiaoRequest request) {
        if (regiaoRepository.existsByNomeIgnoreCaseAndCidadeIgnoreCase(request.getNome().trim(), request.getCidade().trim())) {
            throw new ConflitoException("Já existe uma região '" + request.getNome() + "' na cidade " + request.getCidade());
        }
        Regiao regiao = mapper.map(request, Regiao.class);
        normalizar(regiao);
        return toResponse(regiaoRepository.save(regiao));
    }

    @Transactional(readOnly = true)
    public List<RegiaoResponse> listar() {
        return regiaoRepository.findAll(Sort.by("id")).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public RegiaoResponse buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    public RegiaoResponse atualizar(Long id, RegiaoRequest request) {
        Regiao regiao = buscarEntidade(id);
        if (regiaoRepository.existsByNomeIgnoreCaseAndCidadeIgnoreCaseAndIdNot(request.getNome().trim(), request.getCidade().trim(), id)) {
            throw new ConflitoException("Já existe outra região '" + request.getNome() + "' na cidade " + request.getCidade());
        }
        mapper.map(request, regiao);
        normalizar(regiao);
        return toResponse(regiaoRepository.save(regiao));
    }

    @Transactional
    public void excluir(Long id) {
        Regiao regiao = buscarEntidade(id);
        if (cidadaoRepository.existsByRegiaoId(id) || eventoRepository.existsByRegiaoId(id)) {
            throw new ConflitoException("Região possui cidadãos ou eventos vinculados e não pode ser excluída");
        }
        regiaoRepository.delete(regiao);
    }

    /** Usado pelos demais services para validar a região informada. */
    @Transactional(readOnly = true)
    public Regiao buscarEntidade(Long id) {
        return regiaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Região", id));
    }

    private void normalizar(Regiao regiao) {
        regiao.setNome(regiao.getNome().trim());
        regiao.setCidade(regiao.getCidade().trim());
        regiao.setUf(regiao.getUf().trim().toUpperCase());
    }

    private RegiaoResponse toResponse(Regiao regiao) {
        return mapper.map(regiao, RegiaoResponse.class);
    }
}
