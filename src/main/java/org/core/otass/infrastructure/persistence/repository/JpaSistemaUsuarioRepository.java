package org.core.otass.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.core.otass.application.dto.ListarUsuariosSistemaDTO;
import org.core.otass.application.dto.SistemaUsuarioListadoDTO;

import org.core.otass.infrastructure.persistence.entity.SistemaUsuarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaSistemaUsuarioRepository extends JpaRepository<SistemaUsuarioEntity, Integer>, JpaSpecificationExecutor<SistemaUsuarioEntity> {
 
    @Query("""
        SELECT new org.core.otass.application.dto.SistemaUsuarioListadoDTO(
            sis.id          as  sistema,
            sis.nombre      as nombre,
            sis.descripcion as descripcion, 
            sis.url as url ,
            sisusu.esEliminado as esEliminado,
            sisusu.id as   sistemaporUsuario
        )
        FROM SistemaEntity sis
        JOIN  sis.sistemaUsuarios sisusu
        WHERE sisusu.esEliminado = false
        AND sis.esEliminado = false
        AND sisusu.epsId = :epsId
        AND (:usuarioId IS NULL OR sisusu.usuarioId = :usuarioId)
    """)
    List<SistemaUsuarioListadoDTO> obtenerListaSistemaUsuario(
        @Param("epsId") Integer epsId,
        @Param("usuarioId") Integer usuarioId
    );

    @Query("""
        SELECT new org.core.otass.application.dto.SistemaUsuarioListadoDTO(
            sis.id          as  sistema,
            sis.nombre      as nombre,
            sis.descripcion as descripcion, 
            sis.url as url ,
            sisusu.esEliminado as esEliminado,
            sisusu.id as   sistemaporUsuario
        )
        FROM SistemaEntity sis
        LEFT JOIN sis.sistemaUsuarios sisusu
        ON (:usuarioId IS NULL OR sisusu.usuarioId = :usuarioId)
        AND (:epsId IS NULL OR sisusu.epsId = :epsId)   
        AND sisusu.esEliminado=false
        WHERE  sis.esEliminado= false
    """)
    List<SistemaUsuarioListadoDTO> obtenerSistemas(
        @Param("epsId") Integer epsId,
        @Param("usuarioId") Integer usuarioId
    );

    @Query("""
        SELECT  DISTINCT  new org.core.otass.application.dto.ListarUsuariosSistemaDTO(
            u.id,       
            CONCAT(u.nombre, ' ', u.apellidoPaterno, ' ', u.apellidoMaterno),       
            su.sistema.id,
            su.eps.id
        )
        FROM SistemaUsuarioEntity su
        JOIN su.usuario u
        JOIN u.perfiles up
        JOIN u.roles ur
        WHERE su.eps.id = :epsId
        AND su.sistema.id = :sistemaId
        AND u.epsId = :epsId
        AND su.esEliminado = false
        AND u.esEliminado = false 
        AND up.epsId = :epsId
        AND up.esEliminado = false
        AND up.sistemaId = :sistemaId
        AND ur.epsId = :epsId
        AND ur.sistemaId = :sistemaId
        AND ur.nActivo = true
        AND ur.esEliminado = false  
    """)
    List<ListarUsuariosSistemaDTO> obtenerUsuariosSistema(
        @Param("epsId") Integer epsId,
        @Param("sistemaId") Integer sistemaId
    );

    Optional<List<SistemaUsuarioEntity>> findByEpsIdAndUsuarioIdAndEsEliminadoFalse(Integer epsId, Integer usuarioId);

        @Query("""
        SELECT new org.core.otass.application.dto.ListarUsuariosSistemaDTO(
            u.id,       
            CONCAT(u.nombre, ' ', u.apellidoPaterno, ' ', u.apellidoMaterno),       
            su.sistema.id,
            su.eps.id
        )
        FROM SistemaUsuarioEntity su
        JOIN su.usuario u
        WHERE su.eps.id = :epsId
        AND su.sistema.id = :sistemaId
        AND su.usuarioId= :usuarioOrigen
        AND su.esEliminado = false
        AND u.esEliminado = false 
    """)
    List<ListarUsuariosSistemaDTO> obtenerSistemaPorEps(
        @Param("epsId") Integer epsId,
        @Param("sistemaId") Integer sistemaId,
        @Param("usuarioOrigen") Integer usuarioOrigen
    );


}