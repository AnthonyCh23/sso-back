package org.core.otass.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.core.otass.application.dto.alarmas.AlarmaToListResponseDTO;
import org.core.otass.application.dto.alarmas.AlarmaToVerResponseDTO;
import org.core.otass.infrastructure.persistence.entity.AlarmaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaAlarmaRepository extends JpaRepository<AlarmaEntity, Integer>{
    
    @Query(
        """
            SELECT NEW org.core.otass.application.dto.alarmas.AlarmaToListResponseDTO(
                al.id,
                al.nombre,
                est.nombre,
                tp.nombre
            )
            FROM AlarmaEntity al
            JOIN al.tipoAlarma tp
            JOIN al.estado est
            JOIN al.eps eps
            WHERE eps.id = :epsId
            AND al.esEliminado = false
            AND (:tipoAlarmaId IS NULL OR tp.id = :tipoAlarmaId)
            AND (:estadoId IS NULL OR est.id = :estadoId)
            
        """
    )
    List<AlarmaToListResponseDTO> obtenerAlarmasParaListado(
        @Param("epsId") Integer epsId,
        @Param("tipoAlarmaId") Integer tipoAlarmaId,
        @Param("estadoId") Integer estadoId);

    @Query(
        """
            SELECT NEW org.core.otass.application.dto.alarmas.AlarmaToListResponseDTO(
                al.id,
                al.nombre,
                est.nombre,
                tp.nombre
            )
            FROM AlarmaEntity al
            JOIN al.tipoAlarma tp
            JOIN al.estado est
            JOIN al.eps eps
            WHERE eps.id = :epsId
            AND al.esEliminado = false
            AND (:tipoAlarmaId IS NULL OR tp.id = :tipoAlarmaId)
            AND (:estadoId IS NULL OR est.id = :estadoId)
            
        """
    )
    Page<AlarmaToListResponseDTO> obtenerAlarmasParaListadoPaginacion(
        @Param("epsId") Integer epsId,
        @Param("tipoAlarmaId") Integer tipoAlarmaId,
        @Param("estadoId") Integer estadoId, Pageable pageable);
        


    @Query(
        """
            SELECT NEW org.core.otass.application.dto.alarmas.AlarmaToVerResponseDTO(
                al.id,
                al.nombre,
                al.descripcion,
                al.accionesCorrectivas,
                tp.id,
                ev.id,
                CASE WHEN est.identificador = 'O004' AND est.codigo = '0001' THEN TRUE ELSE FALSE END
            )   
            FROM AlarmaEntity al
            JOIN al.eps eps
            JOIN al.tipoAlarma tp
            JOIN al.evento ev
            JOIN al.estado est
            WHERE eps.id = :epsId
            AND al.esEliminado = false
            AND al.id = :alarmaId
           
        """
    )
    Optional<AlarmaToVerResponseDTO> obtenerAlarma(@Param("epsId") Integer epsId, @Param("alarmaId") Integer alarmaId);

    Optional<AlarmaEntity> findByNombreInternoAndEps_Id(String nombre, Integer epsId);
    
    @Query("""
            SELECT al.nombre
            FROM AlarmaEntity al
            WHERE al.id = :alarmaId
            """)
    String obtenerNombre(@Param("alarmaId") Integer alarmaId);

    @Query("""
            SELECT al
            FROM AlarmaEntity al
            JOIN al.eps eps
            JOIN al.estado est
            WHERE al.codigo = :codigo
            AND eps.id = :epsId
            AND est.codigo = '0001'
            AND est.identificador = 'O004'
            """)
    Optional<AlarmaEntity> obtenerAlarmaPorCodigoYEps(@Param("codigo")String codigo,
        @Param("epsId") Integer epsId);
}
