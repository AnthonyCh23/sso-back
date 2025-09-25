package org.core.otass.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.core.otass.application.dto.ColorDTO;
import org.core.otass.infrastructure.persistence.entity.ColorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaColorRepository extends JpaRepository<ColorEntity, Integer> {

    @Query("""
            SELECT new org.core.otass.application.dto.ColorDTO(
                ce.id as colorId,
                ce.nombre as nombre,
                ce.rgb as rgb,
                ce.codigo as codigo
            )
            FROM ColorEntity ce
            JOIN ce.eps ep
            WHERE ep.id = :epsId
            AND ce.esEliminado = false
    """)
    List<ColorDTO> obtenerListaColor(@Param("epsId") Integer epsId);


    Optional<ColorEntity> findByIdAndEsEliminadoFalse(Integer id);

    @Query("""
        SELECT CAST(ISNULL(MAX(SUBSTRING(ce.codigo, 2, LEN(ce.codigo))), '0') AS int) + 1
        FROM ColorEntity ce
            JOIN ce.eps ep
            WHERE ep.id = :epsId
            AND ce.codigo IS NOT NULL
            """)
    Integer obtenerCodigoColor(
        @Param("epsId") Integer epsId
    );
}
