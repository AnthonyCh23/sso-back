package org.core.otass.infrastructure.persistence.repository;

import java.util.List;

import org.core.otass.infrastructure.persistence.entity.OrdenTrabajoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaOrdenTrabajoColorRangoRepository  extends JpaRepository<OrdenTrabajoEntity, Integer> {
    
    @Query(value = """
        SELECT 
            ord.nOrdenTrabajoId,
            ord.cNroOrden,
            ord.cReferencia,
            ord.nLatitud,
            ord.nLongitud,
            ord.gUbicacionReferencia.STAsText() AS gUbicacionReferencia,
            ord.dFechaCreacion, 
            DATEDIFF(MINUTE, ord.dFechaCreacion, GETDATE()) AS DiferenciaMinutos,
            mg.cValor2
        FROM OrdenTrabajo ord
        inner join MaestroEstado mEst on ord.nEstadoOrdenTrabajoId=mEst.nMaestroEstadoId
        CROSS JOIN MaestroGeneral mg
        WHERE ord.bEsEliminado = 0
        AND CAST(LEFT(mg.cValor, CHARINDEX(',', mg.cValor) - 1) AS INT) 
            <= DATEDIFF(MINUTE, ord.dFechaCreacion, GETDATE())
        AND CAST(RIGHT(mg.cValor, LEN(mg.cValor) - CHARINDEX(',', mg.cValor)) AS INT) 
            >= DATEDIFF(MINUTE, ord.dFechaCreacion, GETDATE())
        AND mg.cCodigo = 'C03'
        AND mEst.cCodigo='0001'
        AND ord.nEpsId = :epsId AND mg.nEpsId = :epsId
    """, nativeQuery = true)
    List<Object[]> obtenerOrdenesColorRango(@Param("nEpsId") Integer epsId);

}
