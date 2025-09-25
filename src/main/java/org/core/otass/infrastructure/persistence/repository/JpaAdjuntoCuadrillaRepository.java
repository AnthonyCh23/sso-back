package org.core.otass.infrastructure.persistence.repository;

import java.util.List;

import org.core.otass.application.dto.AdjuntoCuadrillaDTO;
import org.core.otass.infrastructure.persistence.entity.AdjuntoCuadrillaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaAdjuntoCuadrillaRepository extends JpaRepository<AdjuntoCuadrillaEntity, Integer> {

    @Query(
        """
            SELECT new org.core.otass.application.dto.AdjuntoCuadrillaDTO(
                ad.id as id,
                ad.nombreArchivo as nombreArchivo
            ) 
            FROM AdjuntoCuadrillaEntity ad
            JOIN ad.cuadrilla cua
            WHERE cua.id = :cuadrillaId
        """
    )
    List<AdjuntoCuadrillaDTO> obtenerAdjuntosPorCuadrillaId(@Param("cuadrillaId") Integer cuadrillaId);
    
}
