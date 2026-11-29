package br.com.fiap.simecitizen.repository;

import br.com.fiap.simecitizen.entity.Regiao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RegiaoRepository extends JpaRepository<Regiao, Long> {
    boolean existsByNomeIgnoreCaseAndCidadeIgnoreCase(String nome, String cidade);
    boolean existsByNomeIgnoreCaseAndCidadeIgnoreCaseAndIdNot(String nome, String cidade, Long id);
}
