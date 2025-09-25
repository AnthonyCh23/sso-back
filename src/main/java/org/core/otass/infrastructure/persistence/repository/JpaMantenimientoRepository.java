package org.core.otass.infrastructure.persistence.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.core.otass.application.dto.mantenimiento.ListarCalendarioMantenimientoDTO;
import org.core.otass.application.dto.mantenimiento.ListarExcelMantenimientoDTO;
import org.core.otass.application.dto.mantenimiento.MantenimientoResumenDTO;
import org.core.otass.infrastructure.persistence.entity.MantenimientoEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.transaction.Transactional;

@Transactional
public interface JpaMantenimientoRepository extends JpaRepository<MantenimientoEntity, Integer> {

    @Query("""
        SELECT new org.core.otass.application.dto.mantenimiento.MantenimientoResumenDTO(
            m.id,
            m.numeroOrden,
            m.tipoMantenimiento.nombre,
            m.tipoProgramacion.nombre,
            m.accesorioCodigo,
            m.accesorioNombre
        )
        FROM MantenimientoEntity m
        WHERE m.eps.id = :epsId
    """)
    Page<List<MantenimientoResumenDTO>> listarResumenPorEps(Integer epsId, Pageable pageable);

    @Query("""
        SELECT new org.core.otass.application.dto.mantenimiento.ListarCalendarioMantenimientoDTO(
            m.id,
            m.numeroOrden,
            p.id,
            p.numeroOrdenTrabajo,
            p.fechaInicio,
            CONCAT(m.accesorioNombre, ' ', m.accesorioCodigo),
            m.color.rgb
        )
        FROM MantenimientoEntity m
        LEFT JOIN ProgramacionEntity p 
        ON m.id = p.mantenimiento.id
        WHERE m.eps.id = :epsId
    """)
    List<ListarCalendarioMantenimientoDTO> listarCalendarioMantenimientoPorEps(Integer epsId);

    @Query("""
        SELECT new org.core.otass.application.dto.mantenimiento.MantenimientoResumenDTO(
            m.id,
            m.numeroOrden,
            m.tipoMantenimiento.nombre,
            m.tipoProgramacion.nombre,
            m.accesorioCodigo,
            m.accesorioNombre
        )
        FROM MantenimientoEntity m
        WHERE m.eps.id = :epsId
        AND (:tipoMantenimientoId IS NULL OR m.tipoMantenimiento.id = :tipoMantenimientoId)
        AND (:tipoProgramacionId IS NULL OR m.tipoProgramacion.id = :tipoProgramacionId)
        AND (
            :fechaInicioStart IS NULL OR EXISTS (
                SELECT 1 FROM ProgramacionEntity p
                WHERE p.mantenimiento.id = m.id
                AND p.fechaInicio BETWEEN :fechaInicioStart AND :fechaInicioEnd
            )
        )
    """)
    Page<MantenimientoResumenDTO> listarResumenPorFiltros(
        @Param("epsId") Integer epsId,
        @Param("tipoMantenimientoId") Integer tipoMantenimientoId,
        @Param("tipoProgramacionId") Integer tipoProgramacionId,
        @Param("fechaInicioStart") LocalDateTime fechaInicioStart,
        @Param("fechaInicioEnd") LocalDateTime fechaInicioEnd,
        Pageable pageable
    );

    @Query("""
        SELECT new org.core.otass.application.dto.mantenimiento.ListarExcelMantenimientoDTO(
            m.id,
            m.numeroOrden,
            m.tipoMantenimiento.nombre,
            m.accesorioNombre,
            m.accesorioCodigo,
            m.direccion,
            m.referencia,
            m.latitud,
            m.longitud,
            m.circuito,
            m.ubigeo,
            ts.nombre,
            s.nombre,
            p.fechaInicio,
            a.nombre,
            COALESCE(p.numeroOrdenTrabajo, ''),
            v.codigo,
            c.nombreCuadrilla
        )
        FROM MantenimientoEntity m
        LEFT JOIN m.programaciones p
        LEFT JOIN m.tipoMantenimiento tm
        LEFT JOIN m.tipoProgramacion tp
        LEFT JOIN m.tipoServicio ts
        LEFT JOIN m.servicio s
        LEFT JOIN p.tipoActividad a
        LEFT JOIN PlacaEntity v ON v.id = p.placaId
        LEFT JOIN CuadrillaOrdenEntity c ON c.id = p.cuadrillaId
        WHERE m.eps.id = :epsId
        AND (:tipoMantenimientoId IS NULL OR tm.id = :tipoMantenimientoId)
        AND (:tipoProgramacionId IS NULL OR tp.id = :tipoProgramacionId)
        AND (
            :fechaInicioStart IS NULL OR EXISTS (
                SELECT 1 FROM ProgramacionEntity p
                WHERE p.mantenimiento.id = m.id
                AND p.fechaInicio BETWEEN :fechaInicioStart AND :fechaInicioEnd
            )
        )

    """)
    List<ListarExcelMantenimientoDTO> listarExcelMantenimientoPorEps(@Param("epsId") Integer epsId, 
        @Param("tipoMantenimientoId") Integer tipoMantenimientoId, @Param("tipoProgramacionId") Integer tipoProgramacionId,
        @Param("fechaInicioStart") LocalDateTime fechaInicioStart, @Param("fechaInicioEnd") LocalDateTime fechaInicioEnd);


    @Query("""
        SELECT DISTINCT m
        FROM MantenimientoEntity m
        JOIN m.programaciones p
        WHERE m.eps.id = :epsId
        AND p.fechaInicio >= :inicioDia
        AND p.fechaInicio < :finDia
        AND p.numeroOrdenTrabajo IS NULL
    """)
    List<MantenimientoEntity> listarMantenimientosConProgramacionesPorFecha(
        @Param("epsId") Integer epsId,
        @Param("inicioDia") LocalDateTime inicioDia,
        @Param("finDia") LocalDateTime finDia
    );



}
