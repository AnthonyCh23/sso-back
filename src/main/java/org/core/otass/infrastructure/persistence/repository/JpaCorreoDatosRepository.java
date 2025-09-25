package org.core.otass.infrastructure.persistence.repository;

import org.core.otass.application.dto.CorreoDatosDTO;
import org.core.otass.infrastructure.persistence.entity.CuadrillaOrdenEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;


public interface JpaCorreoDatosRepository extends Repository<CuadrillaOrdenEntity, Integer>{
    
    @Query("""
    SELECT new org.core.otass.application.dto.CorreoDatosDTO(
        c.eps.id,
        c.nombreCuadrilla,
        p.correoNotificacion,
        CONCAT(
            COALESCE(p.primerNombre, ''), ' ',
            COALESCE(p.segundoNombre, ''), ' ',
            COALESCE(p.apellidoPaterno, ''), ' ',
            COALESCE(p.apellidoMaterno, '')
        ),
        COALESCE(met.nombre, '-'),
        COALESCE(pl.codigo, '-')
    )
    FROM CuadrillaOrdenEntity c
    JOIN c.encargado p
    LEFT JOIN c.tipoMovilidad met
    LEFT JOIN c.placa pl
    WHERE c.eps.id = :epsId AND c.id = :cuadrillaId
        AND (met.esEliminado = false OR met IS NULL)
        AND (met.identificador = '5' OR met IS NULL)
    """)
    CorreoDatosDTO obtenerDatosCorreo(@Param("epsId") Integer epsId, @Param("cuadrillaId") Integer cuadrillaId);

}
