package org.core.otass.infrastructure.persistence.repository;

import java.util.List;

import org.core.otass.infrastructure.persistence.entity.CamposPorTipoActivoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaCamposPorTipoActivoRepository extends JpaRepository<CamposPorTipoActivoEntity, Integer> {

    @Query("""
        SELECT cpta
        FROM CamposPorTipoActivoEntity cpta
        WHERE cpta.tipoActivo.id = :tipoActivoId
        AND cpta.aplica = true
        AND (cpta.esEliminado IS NULL OR cpta.esEliminado = false)
    """)
    List<CamposPorTipoActivoEntity> findCamposAplicablesByTipoActivo(@Param("tipoActivoId") Integer tipoActivoId);

}
