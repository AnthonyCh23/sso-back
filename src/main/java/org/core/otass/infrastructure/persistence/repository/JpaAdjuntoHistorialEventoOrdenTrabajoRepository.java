package org.core.otass.infrastructure.persistence.repository;

import java.util.List;

import org.core.otass.infrastructure.persistence.entity.AdjuntoHistorialEventoOrdenTrabajoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaAdjuntoHistorialEventoOrdenTrabajoRepository extends JpaRepository<AdjuntoHistorialEventoOrdenTrabajoEntity, Integer> {
    List<AdjuntoHistorialEventoOrdenTrabajoEntity> findByHistorialEvento_IdAndEsEliminadoFalse(Integer historialEventoId);

}
