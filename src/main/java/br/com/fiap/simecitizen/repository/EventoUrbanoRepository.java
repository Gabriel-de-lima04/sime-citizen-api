package br.com.fiap.simecitizen.repository;

import br.com.fiap.simecitizen.entity.EventoUrbano;
import br.com.fiap.simecitizen.enums.StatusEvento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventoUrbanoRepository extends JpaRepository<EventoUrbano, Long> {
    boolean existsByRegiaoId(Long regiaoId);
    List<EventoUrbano> findByRegiaoIdOrderByDataOcorrenciaDesc(Long regiaoId);
    List<EventoUrbano> findByStatusOrderByGravidadeDescDataOcorrenciaDesc(StatusEvento status);

    /** Ao excluir um cidadão, os eventos que ele reportou são mantidos, apenas sem reportante. */
    @Modifying
    @Query("update EventoUrbano e set e.reportante = null where e.reportante.id = :cidadaoId")
    int desvincularReportante(@Param("cidadaoId") Long cidadaoId);
}
