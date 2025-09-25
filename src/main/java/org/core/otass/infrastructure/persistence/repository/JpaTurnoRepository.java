package org.core.otass.infrastructure.persistence.repository;

import java.util.List;

import org.core.otass.infrastructure.persistence.entity.TurnoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaTurnoRepository extends JpaRepository<TurnoEntity, Integer> {
        List<TurnoEntity> findByEpsIdAndBEsEliminadoFalse(Integer epsId);
}
