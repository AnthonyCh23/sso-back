package org.core.otass.infrastructure.persistence.repository;

import java.util.List;

import org.core.otass.infrastructure.persistence.entity.AdjuntoCatastroActivosOrdenTrabajoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaAdjuntoCatastroActivosOrdenTrabajoRepository extends JpaRepository<AdjuntoCatastroActivosOrdenTrabajoEntity, Integer> {
    List<AdjuntoCatastroActivosOrdenTrabajoEntity> findByCatastroActivo_IdAndEsEliminadoFalse(Integer catastroActivoId);
}
