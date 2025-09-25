package org.core.otass.infrastructure.persistence.repository;

import org.core.otass.infrastructure.persistence.entity.OrdenTrabajoGeoreferenciacionEntity;
import org.core.otass.application.dto.GeoreferenciacionDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Repository
public interface JpaOrdenTrabajoGeoreferenciacionRepository extends JpaRepository<OrdenTrabajoGeoreferenciacionEntity, Integer> {

    @Modifying
    @Transactional
    @Query("UPDATE OrdenTrabajoGeoreferenciacionEntity o SET o.latitud = :latitud, o.longitud = :longitud, " +
           "o.ubicacionReferencia = :ubicacionReferencia, o.referencia = :referencia, " +
           "o.datosComplementariosDireccion = :datosComplementariosDireccion " +
           "WHERE o.idOrdenTrabajo = :id")
    void actualizarGeoreferenciacion(@Param("id") Integer id,
                                     @Param("latitud") BigDecimal latitud,
                                     @Param("longitud") BigDecimal longitud,
                                     @Param("ubicacionReferencia") String ubicacionReferencia,
                                     @Param("referencia") String referencia,
                                     @Param("datosComplementariosDireccion") String datosComplementariosDireccion);

    @Query(value = "SELECT o.nLatitud AS nLatitud, o.nLongitud AS nLongitud, " +
                   "o.gUbicacionReferencia.STAsText() AS gUbicacionReferencia, " +
                   "o.cReferencia AS cReferencia, o.cDatosComplementariosDireccion AS cDatosComplementariosDireccion, " +
                   "CASE " +
                   "    WHEN o.nLatitud IS NOT NULL AND o.nLongitud IS NOT NULL THEN 'Punto de referencia' " +
                   "    WHEN o.gUbicacionReferencia IS NOT NULL THEN 'Área de referencia' " +
                   "    ELSE 'Desconocido' " +
                   "END AS tipoGeoreferencia " +
                   "FROM OrdenTrabajo o WHERE o.nOrdenTrabajoId = :id", nativeQuery = true)
    GeoreferenciacionDTO obtenerGeoreferenciacionPorId(@Param("id") Integer id);
}
