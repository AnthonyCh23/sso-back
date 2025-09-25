package org.core.otass.infrastructure.persistence.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.core.otass.application.dto.reportes.CostosBreakdownDTO;
import org.core.otass.application.dto.reportes.ReporteDetalladoFiltroDTO;
import org.core.otass.application.dto.reportes.ReporteTrabajoRequestDTO;
import org.core.otass.application.dto.valorizacion.ListarValorOrdenTrabajoRequestDTO;
import org.core.otass.application.dto.valorizacion.ListarValorOrdenTrabajoResponseDTO;
import org.core.otass.application.dto.valorizacion.ReporteValorOrdenDTO;
import org.core.otass.application.dto.valorizacion.ReporteValorOrdenPeriodoDTO;
import org.core.otass.infrastructure.persistence.entity.ValorOrdenTrabajoEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaValorOrdenTrabajoRepository extends JpaRepository<ValorOrdenTrabajoEntity, Integer>{

    @Query("""
            SELECT new org.core.otass.application.dto.valorizacion.ListarValorOrdenTrabajoResponseDTO(
                ord.id,
                val.id,
                ord.numeroOrden,
                tip.nombre,
                ord.direccion,
                CONCAT(COALESCE(sup.primerNombre, ''), ' ', COALESCE(sup.segundoNombre, ''), ' ',
                    COALESCE(sup.apellidoPaterno, ''), ' ', COALESCE(sup.apellidoMaterno, '')),
                val.costoRH,
                val.costoRQ,
                val.costoMT,
                val.total,
                val.fechaCreacion
            )
            FROM ValorOrdenTrabajoEntity val
            JOIN val.eps eps
            JOIN val.ordenTrabajo ord
            JOIN ord.tipoOrden tip
            JOIN ord.supervisor sup
            WHERE eps.id = :#{#filtro.epsId}
            AND (:#{#filtro.numeroOrden} IS NULL OR ord.numeroOrden = :#{#filtro.numeroOrden})
            AND (:#{#filtro.tipoOrdenId} IS NULL OR tip.id = :#{#filtro.tipoOrdenId})
            AND (:#{#filtro.areaEncargadoId} IS NULL OR sup.id = :#{#filtro.areaEncargadoId})
            AND (:fechaDesde IS NULL OR val.fechaCreacion >= :fechaDesde)
            AND (:fechaHasta IS NULL OR val.fechaCreacion <= :fechaHasta)
            """)
    Page<ListarValorOrdenTrabajoResponseDTO> obtenerValoracionesConFiltro(@Param("filtro") ListarValorOrdenTrabajoRequestDTO filtro,
        Pageable pageable,@Param("fechaDesde") LocalDateTime fechaDesde,@Param("fechaHasta") LocalDateTime fechaHasta);

    @Query("""
            SELECT new org.core.otass.application.dto.valorizacion.ListarValorOrdenTrabajoResponseDTO(
                val.id,
                ord.numeroOrden,
                tip.nombre,
                ord.direccion,
                CONCAT(COALESCE(sup.primerNombre, ''), ' ', COALESCE(sup.segundoNombre, ''), ' ',
                    COALESCE(sup.apellidoPaterno, ''), ' ', COALESCE(sup.apellidoMaterno, '')),
                val.costoRH,
                val.costoRQ,
                val.costoMT,
                val.total,
                val.fechaCreacion
            )
            FROM ValorOrdenTrabajoEntity val
            JOIN val.eps eps
            JOIN val.ordenTrabajo ord
            JOIN ord.tipoOrden tip
            JOIN ord.supervisor sup
            WHERE ord.id in :ordenTrabajoIds
            """)
    List<ListarValorOrdenTrabajoResponseDTO> obtenerValoracionesHijas(List<Integer> ordenTrabajoIds);
    
    //LISTA LOS VALORES ORDENES DE TRABAJO
    @Query("""
            SELECT new org.core.otass.application.dto.valorizacion.ListarValorOrdenTrabajoResponseDTO(
                ord.id,
                val.id,
                ord.numeroOrden,
                tip.nombre,
                ord.direccion,
                CONCAT(COALESCE(sup.primerNombre, ''), ' ', COALESCE(sup.segundoNombre, ''), ' ',
                    COALESCE(sup.apellidoPaterno, ''), ' ', COALESCE(sup.apellidoMaterno, '')),
                val.costoRH,
                val.costoRQ,
                val.costoMT,
                val.total,
                val.fechaCreacion
            )
            FROM ValorOrdenTrabajoEntity val
            JOIN val.eps eps
            JOIN val.ordenTrabajo ord
            JOIN ord.tipoOrden tip
            JOIN ord.supervisor sup
            WHERE (eps.id = :epsId)            
            """)
    Page<ListarValorOrdenTrabajoResponseDTO> listarValoraciones(@Param("epsId") Integer epsId, Pageable pageable);


     @Query("""
            SELECT new org.core.otass.application.dto.valorizacion.ReporteValorOrdenDTO(
                val.id,
                ord.numeroOrden,
                tip.nombre,
                ord.direccion,
                CONCAT(COALESCE(sup.primerNombre, ''), ' ', COALESCE(sup.segundoNombre, ''), ' ',
                    COALESCE(sup.apellidoPaterno, ''), ' ', COALESCE(sup.apellidoMaterno, '')),
                val.costoRH,
                val.costoRQ,
                val.costoMT,
                val.total
            )
            FROM ValorOrdenTrabajoEntity val
            JOIN val.eps eps
            JOIN val.ordenTrabajo ord
            JOIN ord.tipoOrden tip
            JOIN ord.supervisor sup
            WHERE eps.id = :#{#filtro.epsId}
            AND ord.esEliminado = false
            AND (:#{#filtro.fechaDesde} IS NULL OR val.fechaCreacion >= :#{#filtro.fechaDesde})
            AND (:#{#filtro.fechaHasta} IS NULL OR val.fechaCreacion <= :#{#filtro.fechaHasta})
            ORDER BY val.fechaCreacion DESC
            """)
    List<ReporteValorOrdenDTO> obtenerValoracionesReporte(@Param("filtro") ReporteDetalladoFiltroDTO filtro);

    @Query("""
            SELECT new org.core.otass.application.dto.valorizacion.ReporteValorOrdenPeriodoDTO(
                COUNT(val),
                COALESCE(SUM(val.total), 0)
            )
            FROM ValorOrdenTrabajoEntity val
            JOIN val.eps eps
            JOIN val.ordenTrabajo ord
            WHERE eps.id = :#{#filtro.epsId}
            AND ord.esEliminado = false
            AND (:#{#filtro.fechaDesde} IS NULL OR val.fechaCreacion >= :#{#filtro.fechaDesde})
            AND (:#{#filtro.fechaHasta} IS NULL OR val.fechaCreacion <= :#{#filtro.fechaHasta})
            
            """)
    ReporteValorOrdenPeriodoDTO obtenerValoracionesPeriodosReporte(@Param("filtro") ReporteTrabajoRequestDTO filtro);


    @Query("""
        SELECT new org.core.otass.application.dto.reportes.CostosBreakdownDTO(
            COALESCE(SUM(val.costoRH), 0),
            COALESCE(SUM(val.costoRQ), 0),
            COALESCE(SUM(val.costoMT), 0)
        )
        FROM ValorOrdenTrabajoEntity val
        JOIN val.eps eps
        JOIN val.ordenTrabajo ord
        WHERE eps.id = :#{#filtro.epsId}
        AND ord.esEliminado = false
        AND (:#{#filtro.fechaDesde} IS NULL OR val.fechaCreacion >= :#{#filtro.fechaDesde})
        AND (:#{#filtro.fechaHasta} IS NULL OR val.fechaCreacion <= :#{#filtro.fechaHasta})
        """)
    CostosBreakdownDTO obtenerSumaCostosBreakdown(@Param("filtro") ReporteTrabajoRequestDTO filtro);


    Optional<ValorOrdenTrabajoEntity> findByOrdenTrabajo_Id(Integer ordenTrabajoId);
}
