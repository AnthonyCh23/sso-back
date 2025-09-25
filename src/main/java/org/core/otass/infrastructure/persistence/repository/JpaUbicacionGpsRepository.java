package org.core.otass.infrastructure.persistence.repository;

import java.util.List;

import org.core.otass.infrastructure.persistence.entity.UbicacionGpsEntity;
import org.core.otass.infrastructure.persistence.projection.UbicacionCuadrillaProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaUbicacionGpsRepository extends JpaRepository<UbicacionGpsEntity, Integer> {

     @Query(value = """
                SELECT
                    sub.cuadrillaId AS cuadrillaId,
                    sub.latitud AS latitud,
                    sub.longitud AS longitud,
                    sub.icono AS icono,
                    sub.color AS color,
                    sub.nombreCuadrilla AS nombreCuadrilla,
                    sub.numeroOrden AS numeroOrden,
                    sub.estadoOrden AS estadoOrden,
                    (
                        SELECT COUNT(DISTINCT otc2.nOrdenTrabajoId)
                        FROM OrdenTrabajoCuadrilla otc2
                        JOIN OrdenTrabajo o2 ON o2.nOrdenTrabajoId = otc2.nOrdenTrabajoId
                        JOIN MaestroEstado Mae on o2.nEstadoOrdenTrabajoId=Mae.nMaestroEstadoId
                        WHERE otc2.nCuadrillaId = sub.cuadrillaId
                        AND Mae.cCodigo NOT IN ('0004', '0005', '0007', '0008')
                        AND o2.bEsEliminado = 0
                    ) AS cantidadOrdenes,
                    (
                SELECT TOP 1 mg.cValor2
                FROM MaestroGeneral mg
                WHERE mg.cCodigo = 'C02'
                AND CAST(LEFT(mg.cValor, CHARINDEX(',', mg.cValor) - 1) AS INT) <=
                    (
                        SELECT COUNT(DISTINCT otc2.nOrdenTrabajoId)
                        FROM OrdenTrabajoCuadrilla otc2
                        JOIN OrdenTrabajo o2 ON o2.nOrdenTrabajoId = otc2.nOrdenTrabajoId
                        JOIN MaestroEstado Mae on o2.nEstadoOrdenTrabajoId=Mae.nMaestroEstadoId
                        WHERE otc2.nCuadrillaId = sub.cuadrillaId
                        AND Mae.cCodigo NOT IN ('0004', '0005', '0007', '0008')
                        AND o2.bEsEliminado = 0
                    )
                AND CAST(RIGHT(mg.cValor, LEN(mg.cValor) - CHARINDEX(',', mg.cValor)) AS INT) >=
                    (
                        SELECT COUNT(DISTINCT otc2.nOrdenTrabajoId)
                        FROM OrdenTrabajoCuadrilla otc2
                        JOIN OrdenTrabajo o2 ON o2.nOrdenTrabajoId = otc2.nOrdenTrabajoId
                        JOIN MaestroEstado Mae on o2.nEstadoOrdenTrabajoId=Mae.nMaestroEstadoId
                        WHERE otc2.nCuadrillaId = sub.cuadrillaId
                        AND Mae.cCodigo NOT IN ('0004', '0005', '0007', '0008')
                        AND o2.bEsEliminado = 0
                    )
            ) AS codigoColorOrdenes
                FROM (
                    SELECT
                        c.nCuadrillaId AS cuadrillaId,
                        g.nLatitud AS latitud,
                        g.nLongitud AS longitud,
                        i.cNombre AS icono,
                        co.cRgb AS color,
                        c.cNombre AS nombreCuadrilla,
                        o.cNroOrden AS numeroOrden,
                        o.nEstadoOrdenTrabajoId AS estadoOrden,
                        ROW_NUMBER() OVER (PARTITION BY c.nCuadrillaId, o.nOrdenTrabajoId ORDER BY g.dFechaCreacion DESC) AS rn
                    FROM OrdenTrabajoCuadrilla otc
                    JOIN Cuadrilla c ON c.nCuadrillaId = otc.nCuadrillaId AND c.bEsEliminado = 0
                    JOIN CuadrillaDispositivo cd ON cd.nCuadrillaId = c.nCuadrillaId
                    JOIN DispositivoMovil d ON d.nDispositivoMovilId = cd.nDispositivoId AND d.bEsEliminado = 0
                    JOIN UbicacionGps g ON g.nDispositivoId = d.nDispositivoMovilId
                    JOIN OrdenTrabajo o ON o.nOrdenTrabajoId = otc.nOrdenTrabajoId AND o.bEsEliminado = 0
                    JOIN MaestroEstado Mae on o.nEstadoOrdenTrabajoId=Mae.nMaestroEstadoId
                    AND Mae.cCodigo NOT IN ('0004', '0005', '0007', '0008')
                    JOIN Icono i ON i.nEpsId = c.nEpsId AND i.nIconoId = c.nIconoId
                    JOIN Color co ON co.nColorId = c.nColorId
                    WHERE c.nEpsId = :epsId
                ) AS sub
                WHERE sub.rn = 1
                """, nativeQuery = true)
    List<UbicacionCuadrillaProjection> obtenerUbicacionCuadrillaPorEps(@Param("epsId") Integer epsId);

    @Query(value = """ 
        SELECT TOP 1
            c.nCuadrillaId AS cuadrillaId,
            g.nLatitud AS latitud,
            g.nLongitud AS longitud
        FROM OrdenTrabajoCuadrilla otc
        JOIN Cuadrilla c ON c.nCuadrillaId = otc.nCuadrillaId AND c.bEsEliminado = 0
        JOIN CuadrillaDispositivo cd ON cd.nCuadrillaId = c.nCuadrillaId
        JOIN DispositivoMovil d ON d.nDispositivoMovilId = cd.nDispositivoId AND d.bEsEliminado = 0
        JOIN UbicacionGps g ON g.nDispositivoId = d.nDispositivoMovilId
        WHERE c.nEpsId = :epsId and c.nCuadrillaId = :cuadrillaId
        ORDER BY g.dFechaCreacion DESC
        """, nativeQuery = true)
UbicacionCuadrillaProjection obtenerUbicacionCuadrillaPorEpsPorIdCuadrilla(@Param("epsId") Integer epsId, @Param("cuadrillaId") Integer cuadrillaId);


}