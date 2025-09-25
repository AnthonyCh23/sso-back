package org.core.otass.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.core.otass.application.dto.EventoMovilResponseDTO;
import org.core.otass.application.dto.EventoResponseDTO;
import org.core.otass.application.dto.eventos.EventoToListResponseDTO;
import org.core.otass.infrastructure.persistence.entity.EventoEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaEventoRepository extends JpaRepository<EventoEntity, Integer>{

    @Query(
        """
            SELECT NEW org.core.otass.application.dto.eventos.EventoToListResponseDTO(
                ev.id,
                ev.nombre,
                tp.id
            )
            FROM EventoEntity ev
            JOIN ev.eps eps
            JOIN ev.tipoAlarma tp
            WHERE eps.id = :epsId
            AND ev.esEliminado = false
            AND (:tipoAlarmaId IS NULL OR tp.id = :tipoAlarmaId)
            
        """
    )
    List<EventoToListResponseDTO> listarEventos(@Param("epsId") Integer epsId,
        @Param("tipoAlarmaId") Integer tipoAlarmaId);
    
    @Query("""
        SELECT NEW org.core.otass.application.dto.EventoMovilResponseDTO(
            ev.id as id,
            ev.nombre as nombre,
            ev.codigo as codigo,
            ev.descripcion as descripcion
        )
        FROM EventoEntity ev
        JOIN ev.eps eps
        WHERE eps.id = :epsId
        AND ev.identificador = :identificador
        AND (:codigo IS NULL OR :codigo = '' OR ev.codigo = :codigo)
        AND ev.esEliminado = false
    """)
    List<EventoMovilResponseDTO> listarEventosMovil(
        @Param("epsId") Integer epsId,
        @Param("identificador") String identificador,
        @Param("codigo") String codigo
    );

    @Query("""
        SELECT new org.core.otass.application.dto.EventoResponseDTO(
            e.id,
            e.eps.id,
            e.nombre,
            e.codigo,
            e.descripcion,
            e.identificador,
            e.tipoAlarma.id,
            e.habilitaCambioEstado,
            e.esEliminado,
            e.feachaCreacion,
            e.fechaModificacion
        )
        FROM EventoEntity e
        WHERE  (:epsId IS NULL OR e.eps.id = :epsId)
          AND (:identificador IS NULL OR e.identificador = :identificador)
          AND (:codigo IS NULL OR e.codigo = :codigo)
    """)
    Page<EventoResponseDTO> buscarEventosOpcionalPaginado(
        @Param("epsId") Integer epsId,
        @Param("identificador") String identificador,
        @Param("codigo") String codigo,
        Pageable pageable
    );

    @Query("""
        SELECT e FROM EventoEntity e
        WHERE e.eps.id = :epsId
          AND e.identificador = :identificador
          AND e.codigo IN ('0001', '0003') 
          AND e.esEliminado = false
    """)
    List<EventoEntity> obtenerEventosLeyenda(@Param("epsId") Integer epsId, @Param("identificador") String identificador);


    Optional<EventoEntity> findByEps_IdAndIdentificadorAndCodigo(Integer epsId, String identificador, String codigo);
    
}
