package org.core.otass.infrastructure.persistence.repository;

import org.core.otass.domain.model.HistorialGeolocalizacionOrden;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaHistorialGeolocalizacionOrdenRepository extends JpaRepository<HistorialGeolocalizacionOrden, Integer> {

    @Query(value = """
        SELECT 
            hgo.nHistorialGeolocalizacionOrdenId,
            ot.cNroOrden, 
            ot.nTipoOrdenId, 
            CONCAT(hgo.nLatitud, ' / ', hgo.nLongitud), 
            hgo.dFechaCreacion, 
            hgo.nEstadoId,
            me.cDescripcion AS EstadoDescripcion,
            mt.cDescripcion AS TipoOrdenDescripcion,
            me.cColor AS ColorEstado
        FROM HistorialGeolocalizacionOrden hgo
        JOIN OrdenTrabajo ot ON hgo.nOrdenTrabajoId = ot.nOrdenTrabajoId
        JOIN MaestroEstado me ON hgo.nEstadoId = me.nMaestroEstadoId
        JOIN MaestroTipo mt ON ot.nTipoOrdenId = mt.nMaestroTipoId
        WHERE (:nroOrden IS NULL OR ot.cNroOrden = :nroOrden)
          AND (:tipoOrden IS NULL OR ot.nTipoOrdenId = :tipoOrden)
          AND (:estado IS NULL OR hgo.nEstadoId = :estado)
          AND (hgo.bEsEliminado = 0 OR hgo.bEsEliminado IS NULL)
          AND (:nEpsId IS NULL OR hgo.nEpsId = :nEpsId)
          AND(me.cIdentificador = 'O003')
          AND(mt.cIdentificador = '1')
    """, nativeQuery = true)
    List<Object[]> filtrarGeolocalizaciones(
        @Param("nroOrden") String nroOrden,
        @Param("tipoOrden") Integer tipoOrden,
        @Param("estado") Integer estado,
        @Param("nEpsId") Integer nEpsId
    );

    @Query(value = """
    SELECT 
        hgo.nHistorialGeolocalizacionOrdenId,
        ot.cNroOrden, 
        ot.nTipoOrdenId, 
        CONCAT(hgo.nLatitud, ' / ', hgo.nLongitud), 
        hgo.dFechaCreacion, 
        hgo.nEstadoId,
        me.cDescripcion AS EstadoDescripcion,
        mt.cDescripcion AS TipoOrdenDescripcion,
        me.cColor AS ColorEstado
    FROM HistorialGeolocalizacionOrden hgo
    JOIN OrdenTrabajo ot ON hgo.nOrdenTrabajoId = ot.nOrdenTrabajoId
    JOIN MaestroEstado me ON hgo.nEstadoId = me.nMaestroEstadoId
    JOIN MaestroTipo mt ON ot.nTipoOrdenId = mt.nMaestroTipoId
    WHERE (:nroOrden IS NULL OR ot.cNroOrden = :nroOrden)
      AND (:tipoOrden IS NULL OR ot.nTipoOrdenId = :tipoOrden)
      AND (:estado IS NULL OR hgo.nEstadoId = :estado)
      AND (hgo.bEsEliminado = 0 OR hgo.bEsEliminado IS NULL)
      AND (:nEpsId IS NULL OR hgo.nEpsId = :nEpsId)
      AND(me.cIdentificador = 'O003')
      AND(mt.cIdentificador = '1')
    """, 
    countQuery = """
        SELECT COUNT(*)
        FROM HistorialGeolocalizacionOrden hgo
        JOIN OrdenTrabajo ot ON hgo.nOrdenTrabajoId = ot.nOrdenTrabajoId
        JOIN MaestroEstado me ON hgo.nEstadoId = me.nMaestroEstadoId
        JOIN MaestroTipo mt ON ot.nTipoOrdenId = mt.nMaestroTipoId
        WHERE (:nroOrden IS NULL OR ot.cNroOrden = :nroOrden)
        AND (:tipoOrden IS NULL OR ot.nTipoOrdenId = :tipoOrden)
        AND (:estado IS NULL OR hgo.nEstadoId = :estado)
        AND (hgo.bEsEliminado = 0 OR hgo.bEsEliminado IS NULL)
        AND (:nEpsId IS NULL OR hgo.nEpsId = :nEpsId)
        AND(me.cIdentificador = 'O003')
        AND(mt.cIdentificador = '1')
    """,
    nativeQuery = true)
    Page<Object[]> filtrarGeolocalizacionesPaginado(
        @Param("nroOrden") String nroOrden,
        @Param("tipoOrden") Integer tipoOrden,
        @Param("estado") Integer estado,
        @Param("nEpsId") Integer nEpsId,
        Pageable pageable
    );

    @Query(value = """
    SELECT 
        ot.cNroOrden, 
        hgo.nUsuarioRegistraId, 
        CASE 
            WHEN ot.nLatitud IS NOT NULL AND ot.nLongitud IS NOT NULL 
                THEN CONCAT(ot.nLatitud, ' / ', ot.nLongitud)
            ELSE ot.gUbicacionReferencia.STAsText()
        END as georeferenciaOriginal,
        CONCAT(hgo.nLatitud, ' / ', hgo.nLongitud) as georeferenciaCorregida,  
        hgo.dFechaCreacion, 
        hgo.cComentarioCaptura,
        ot.cDatosComplementariosDireccion,
        ot.cReferencia
    FROM HistorialGeolocalizacionOrden hgo
    JOIN OrdenTrabajo ot ON hgo.nOrdenTrabajoId = ot.nOrdenTrabajoId
    WHERE hgo.nHistorialGeolocalizacionOrdenId = :historialId
    AND (hgo.bEsEliminado = 0 OR hgo.bEsEliminado IS NULL)
""", nativeQuery = true)
List<Object[]> obtenerDatosCombinados(@Param("historialId") Integer historialId);

List<HistorialGeolocalizacionOrden> findByOrdenTrabajoIdAndEstadoId(Integer ordenTrabajoId, Integer estadoId);

List<HistorialGeolocalizacionOrden> findByOrdenTrabajoId(Integer ordenTrabajoId);

List<HistorialGeolocalizacionOrden> findByOrdenTrabajoIdAndEsEliminadoFalse(Integer nOrdenTrabajoId);
}
