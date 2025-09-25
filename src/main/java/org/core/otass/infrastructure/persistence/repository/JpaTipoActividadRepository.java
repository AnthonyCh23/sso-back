package org.core.otass.infrastructure.persistence.repository;

import java.util.List;

import org.core.otass.infrastructure.persistence.entity.TipoActividadEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaTipoActividadRepository extends JpaRepository<TipoActividadEntity, Integer> {
    List<TipoActividadEntity> findByEps_IdAndEsEliminadoFalse(Integer epsId);
}
