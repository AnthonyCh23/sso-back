package org.core.otass.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.core.otass.infrastructure.persistence.entity.MaterialEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface JpaMaterialRepository extends JpaRepository<MaterialEntity, Integer>, JpaSpecificationExecutor<MaterialEntity> {
    Page<MaterialEntity> findByEps_IdAndEsActivoTrue(Integer epsId, Pageable pageable);
    boolean existsByCodigoAndEpsId(String codigo, Integer epsId);
    Optional<MaterialEntity> findByCodigoAndEps_Id(String codigo, Integer epsId);
    List<MaterialEntity> findByCodigoContainingAndEps_IdAndEsActivoTrue(String codigo, Integer epsId);
    List<MaterialEntity> findByNombreContainingIgnoreCaseAndEps_IdAndEsActivoTrue(String nombre, Integer epsId);

}
