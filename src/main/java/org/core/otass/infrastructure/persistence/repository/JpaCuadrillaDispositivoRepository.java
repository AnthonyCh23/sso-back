package org.core.otass.infrastructure.persistence.repository;

import java.util.Optional;

import org.core.otass.infrastructure.persistence.entity.CuadrillaDispositivoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaCuadrillaDispositivoRepository extends JpaRepository<CuadrillaDispositivoEntity, Integer> {
    Optional<CuadrillaDispositivoEntity> findByCuadrilla_Id(Integer cuadrillaId);
}
