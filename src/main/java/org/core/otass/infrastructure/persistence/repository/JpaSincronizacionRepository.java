package org.core.otass.infrastructure.persistence.repository;

import java.util.Optional;

import org.core.otass.infrastructure.persistence.entity.SincronizacionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaSincronizacionRepository extends JpaRepository<SincronizacionEntity, Integer> {
    Optional<SincronizacionEntity> findTopByUsuarioIdOrderByFechaInicioDesc(Integer usuarioId);
    boolean existsByUsuarioIdAndFechaFinIsNull(Integer usuarioId);
}
