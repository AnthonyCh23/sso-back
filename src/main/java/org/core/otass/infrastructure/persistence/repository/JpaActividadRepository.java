package org.core.otass.infrastructure.persistence.repository;

import org.core.otass.infrastructure.persistence.entity.ActividadEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JpaActividadRepository extends JpaRepository<ActividadEntity, Integer> {
    List<ActividadEntity> findByTipoActividad_IdAndEsEliminadoFalse(Integer tipoActividadId);
}