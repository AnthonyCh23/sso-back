package org.core.otass.infrastructure.persistence.repository;

import java.util.List;

import org.core.otass.application.dto.DatosCuadrillaAtendidoDTO;
import org.core.otass.application.dto.EventoMovilResponseDTO;
import org.core.otass.application.dto.eventos.CuadrillaEventoResponseDTO;
import org.core.otass.infrastructure.persistence.entity.HistorialEventoOrdenTrabajoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaHistorialEventoOrdenTrabajoRepository extends JpaRepository<HistorialEventoOrdenTrabajoEntity, Integer> {

    @Query("""
        SELECT NEW org.core.otass.application.dto.EventoMovilResponseDTO(
            ev.id as id,
            ev.nombre as nombre,
            ev.codigo as codigo,
            ev.descripcion as descripcion,
            CASE WHEN he.id IS NULL THEN false ELSE true END AS checked
        )
        FROM EventoEntity ev
        JOIN ev.eps eps
        LEFT JOIN HistorialEventoOrdenTrabajoEntity he ON he.eventoId.id = ev.id AND he.ordenTrabajoId = :ordenTrabajoId AND he.cuadrillaId = :cuadrillaId
        WHERE eps.id = :epsId
        AND ev.identificador = :identificador
        AND ev.esEliminado = false
    """)
    List<EventoMovilResponseDTO> obtenerEventosPorOrdenTrabajo(
        @Param("epsId") Integer epsId,
        @Param("identificador") String identificador,
        @Param("ordenTrabajoId") Integer ordenTrabajoId,
        @Param("cuadrillaId") Integer cuadrillaId
    );



    @Query("""
        SELECT NEW org.core.otass.application.dto.DatosCuadrillaAtendidoDTO(
            c.id AS idCuadrilla,
            c.nombreCuadrilla AS nomCuadrilla,
            t.nombre AS nomTipoCuadrilla
        )
        FROM HistorialEventoOrdenTrabajoEntity he
        JOIN OrdenTrabajoEntity ot ON he.ordenTrabajoId = ot.id
        JOIN CuadrillaOrdenEntity c ON he.cuadrillaId = c.id
        JOIN c.tipoCuadrilla t
        JOIN EventoEntity e ON he.eventoId.id = e.id
        WHERE e.codigo = '0003' AND he.ordenTrabajoId = :ordenTrabajoId
        ORDER BY he.fechaCreacion ASC
    """)
    List<DatosCuadrillaAtendidoDTO> obtenerDatosCuadrillaAtendidoOrdenado(
        @Param("ordenTrabajoId") Integer ordenTrabajoId
    );

    @Query("""
        SELECT NEW org.core.otass.application.dto.eventos.CuadrillaEventoResponseDTO(
            he.id,
            c.nombreCuadrilla,
            he.fechaCreacion,
            e.nombre,
            he.motivo
        )
        FROM HistorialEventoOrdenTrabajoEntity he
        JOIN CuadrillaOrdenEntity c ON he.cuadrillaId = c.id
        JOIN EventoEntity e ON he.eventoId.id = e.id
        WHERE he.ordenTrabajoId = :ordenTrabajoId
        AND c.esEliminado = false
    """)
    List<CuadrillaEventoResponseDTO> listarEventosPorOrdenTrabajo(
        @Param("ordenTrabajoId") Integer ordenTrabajoId
    );

    List<HistorialEventoOrdenTrabajoEntity> findByOrdenTrabajoIdOrderByFechaCreacionDesc(Integer ordenTrabajoId);
    
}
