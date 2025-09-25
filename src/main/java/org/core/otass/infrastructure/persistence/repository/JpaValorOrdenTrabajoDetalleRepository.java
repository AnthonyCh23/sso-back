package org.core.otass.infrastructure.persistence.repository;

import java.util.List;
import org.core.otass.application.dto.reportes.ReporteDetalladoFiltroDTO;
import org.core.otass.application.dto.valorizacion.DetalleDTO;
import org.core.otass.application.dto.valorizacion.ReporteValorOrdenDetalleDTO;
import org.core.otass.infrastructure.persistence.entity.ValorOrdenTrabajoDetalleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaValorOrdenTrabajoDetalleRepository
        extends JpaRepository<ValorOrdenTrabajoDetalleEntity, Integer> {


    @Query("""
            SELECT new org.core.otass.application.dto.valorizacion.DetalleDTO(
                val.id,
                tip.nombre,
                COALESCE(mat.codigo, car.codigo),
                COALESCE(mat.nombre, CONCAT(COALESCE(per.primerNombre, ''), ' ',
                    COALESCE(per.segundoNombre, ''), ' ', COALESCE(per.apellidoPaterno, ''),
                     ' ', COALESCE(per.apellidoMaterno, ''))),
                COALESCE(mt.nombre, 'Hrs'),
                val.valorMedida,
                val.costo,
                val.total
            )
            FROM ValorOrdenTrabajoDetalleEntity val
            JOIN val.tipoValor tip
            LEFT JOIN val.personal per
            LEFT JOIN val.cargo car
            LEFT JOIN val.material mat
            LEFT JOIN mat.unidadMedida mt
            JOIN val.valorOrden vao
            JOIN vao.ordenTrabajo ord
            WHERE ord.id = :ordenTrabajoId
            AND tip.id = :tipoId
            AND val.esEliminado = false
            """)
    List<DetalleDTO> obtenerDetallePorOrdenTrabajoId(Integer ordenTrabajoId, Integer tipoId);


    @Query("""
            SELECT new org.core.otass.application.dto.valorizacion.DetalleDTO(
                val.id,
                tip.nombre,
                mat.codigo,
                mat.nombre,
                mat.unidadMedida.nombre,
                val.valorMedida,
                val.costo,
                val.total
            )
            FROM ValorOrdenTrabajoDetalleEntity val
            JOIN val.tipoValor tip
            JOIN val.material mat
            JOIN val.valorOrden vao
            JOIN vao.ordenTrabajo ord
            WHERE ord.id = :ordenTrabajoId
            AND tip.codigo <> '001'
            AND val.esEliminado = false
            """)
    List<DetalleDTO> obtenerDetalleMaterialesPorOrdenTrabajoId(Integer ordenTrabajoId);

    @Query("""
            SELECT new org.core.otass.application.dto.valorizacion.ReporteValorOrdenDetalleDTO(
                val.id,
                ord.numeroOrden,
                COALESCE(ord.numeroConexion,'0000000'),
                ord.cliente,
                ord.direccion,
                ser.nombre,
                val.fechaCreacion,
                tval.nombre,
                COALESCE(car.cNombre, mat.nombre),
                val.valorMedida,
                val.costo,
                val.total
            )
            FROM ValorOrdenTrabajoDetalleEntity val
            JOIN val.valorOrden vor
            JOIN vor.eps eps
            JOIN vor.ordenTrabajo ord
            JOIN ord.servicio ser
            JOIN val.tipoValor tval
            LEFT JOIN val.cargo car
            LEFT JOIN val.material mat
            WHERE eps.id = :#{#filtro.epsId}
            AND ord.esEliminado = false
            AND val.esEliminado = false
            AND (:#{#filtro.fechaDesde} IS NULL OR val.fechaCreacion >= :#{#filtro.fechaDesde})
            AND (:#{#filtro.fechaHasta} IS NULL OR val.fechaCreacion <= :#{#filtro.fechaHasta})
            ORDER BY val.fechaCreacion DESC
            """)
    List<ReporteValorOrdenDetalleDTO> obtenerValoracionesDetalleReporte(
            @Param("filtro") ReporteDetalladoFiltroDTO filtro);
}
