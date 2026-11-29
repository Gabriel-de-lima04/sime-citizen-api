package br.com.fiap.simecitizen.repository;

import br.com.fiap.simecitizen.entity.AlertaUrbano;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertaUrbanoRepository extends JpaRepository<AlertaUrbano, Long> {
    boolean existsByEventoId(Long eventoId);
    List<AlertaUrbano> findByAtivoTrueOrderByDataEmissaoDesc();
}
