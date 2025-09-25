package org.core.otass.infrastructure.persistence.repository;

import java.util.List;

import org.core.otass.application.dto.UbigeoDTO;
import org.core.otass.application.dto.UbigeoDetalleDTO;
import org.core.otass.infrastructure.persistence.entity.UbigeoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaUbigeoRepository extends JpaRepository<UbigeoEntity, Integer> {

    @Query("""
            SELECT new org.core.otass.application.dto.UbigeoDTO(
            ue.id as id,
            ue.codigoUbigeo as codigo,
            ue.nombre as nombre
            )
            FROM UbigeoEntity ue
            WHERE ue.esEliminado = false
            AND ue.nivel = :nivel
            """)
    List<UbigeoDTO> obtenerUbigeoPorNivel(@Param("nivel") int nivel);


    @Query("""
        SELECT new org.core.otass.application.dto.UbigeoDTO(
        ue.id as id,
        ue.codigoUbigeo as codigo,
        ue.nombre as nombre
        )
        FROM UbigeoEntity ue
        WHERE ue.esEliminado = false
        AND ue.nivel = :nivel
        AND ue.codigoUbigeoParent = :parentId
        """)
    List<UbigeoDTO> obtenerUbigeoPorNivelYParent(@Param("nivel") int nivel, @Param("parentId") String parentId);

   @Query("""
        SELECT new org.core.otass.application.dto.UbigeoDetalleDTO(
        u.codigoUbigeoCompleto, u.nombre, u.id, 
        p.nombre, p.id, d.nombre, d.id
        ) 
        FROM UbigeoEntity u 
        INNER JOIN UbigeoEntity p ON u.codigoUbigeoParent = p.codigoUbigeoCompleto 
        INNER JOIN UbigeoEntity d ON p.codigoUbigeoParent = d.codigoUbigeoCompleto 
        WHERE u.codigoUbigeoCompleto = :codigo
        """)
    UbigeoDetalleDTO obtenerDetallePorCodigo(@Param("codigo") String codigoUbigeoCompleto);
}
