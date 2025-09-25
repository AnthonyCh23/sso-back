package org.core.otass.infrastructure.persistence.repository;

import java.util.List;

import org.core.otass.application.dto.HistorialEstadoOrdenResponseDTO;
import org.core.otass.infrastructure.persistence.entity.HistorialEstadoOrdenTrabajoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaHistorialEstadoOrdentrabajo extends JpaRepository<HistorialEstadoOrdenTrabajoEntity, Integer>{

    @Query("""
        SELECT new org.core.otass.application.dto.HistorialEstadoOrdenResponseDTO(
            h.id,
            eoa.id,
            eon.id,
            h.motivo,
            cua.id,
            h.fechaCreacion,
            h.latitud,
            h.longitud,
            h.linea,
            cua.nombreCuadrilla,
            eon.nombre,
            eon.color,
            ord.fechaInicio
        )
        FROM HistorialEstadoOrdenTrabajoEntity h
        JOIN h.estadoOrdenAnterior eoa
        JOIN h.estadoOrdenNuevo eon
        LEFT JOIN h.cuadrilla cua
        JOIN h.ordenTrabajo ord
        WHERE ord.id = :ordenTrabajoId
        ORDER BY h.fechaCreacion DESC
    """)
    List<HistorialEstadoOrdenResponseDTO> findHistorialByOrdenTrabajoId(@Param("ordenTrabajoId") Integer ordenTrabajoId);

    @Query("""
                SELECT h
                FROM HistorialEstadoOrdenTrabajoEntity h
                WHERE h.ordenTrabajo.id = :ordenTrabajoId
                  AND h.estadoOrdenNuevo.codigo IN ('0001', '0002', '0008')
                ORDER BY h.fechaCreacion DESC
            """)
    List<HistorialEstadoOrdenTrabajoEntity> findByOrdenTrabajoIdAndCodigoFiltrado(
            @Param("ordenTrabajoId") Integer ordenTrabajoId);

    List<HistorialEstadoOrdenTrabajoEntity> findByOrdenTrabajoIdOrderByFechaCreacionDesc(Integer ordenTrabajoId);
}
