package org.core.otass.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.core.otass.application.dto.SistemaListadoDTO;
import org.core.otass.application.dto.SistemasDTO;
import org.core.otass.infrastructure.persistence.entity.SistemaEntity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.lang.NonNull;
import jakarta.transaction.Transactional;

public interface JpaSistemaRepository extends JpaRepository<SistemaEntity, Integer>, JpaSpecificationExecutor<SistemaEntity> {
    @Query("""
        SELECT DISTINCT new org.core.otass.application.dto.SistemaListadoDTO(
            sis.id          as  sistema,
            sis.nombre      as nombre,
            sis.descripcion as descripcion,
            sis.logo as url
        )
        FROM SistemaUsuarioEntity sisusu
        JOIN  sisusu.sistema sis
        WHERE sisusu.esEliminado = false
        AND (:epsId IS NULL OR sisusu.epsId = :epsId)
    """)
    List<SistemaListadoDTO> obtenerListaSistema(
        @Param("epsId") Integer epsId
    );

    @Query("""
        SELECT DISTINCT new org.core.otass.application.dto.SistemaListadoDTO(
            sis.id          as  sistema,
            sis.nombre      as nombre,
            sis.descripcion as descripcion,
            sis.logo as url
        )
        FROM SistemaUsuarioEntity sisusu
        JOIN  sisusu.sistema sis
        WHERE sisusu.esEliminado = false
        AND sis.esEliminado = false
        AND (:epsId IS NULL OR sisusu.epsId = :epsId)
        AND sisusu.usuarioId  = CASE WHEN :usuarioId = 0 THEN sisusu.usuarioId ELSE :usuarioId END
    """)
    List<SistemaListadoDTO> obtenerListaSistemaPorUsuario(
        @Param("epsId") Integer epsId,
        @Param("usuarioId") Integer usuarioId
    );

    @Query("""
        SELECT new org.core.otass.application.dto.SistemasDTO(
            sis.id as  sistema,
            sis.nombre as nombre,
            sis.descripcion as descripcion,
            sis.url as url,
            sis.logo as logo,
            sis.orden as orden,
            sis.esEliminado as esEliminado
        )
        FROM SistemaEntity sis
        where sis.nombre LIKE CONCAT('%', :nombre, '%')
        AND sis.descripcion LIKE CONCAT('%', :descripcion, '%')
        AND (sis.esEliminado = :esEliminado OR :esEliminado IS NULL)
    """)
    Page<SistemasDTO> obtenerSistemasPaginado(
        String nombre,
        String descripcion,
        Boolean esEliminado,
        Pageable pageable
    );

    @Query("""
        SELECT new org.core.otass.application.dto.SistemasDTO(
            sis.id as  sistema,
            sis.nombre as nombre,
            sis.descripcion as descripcion
        )
        FROM SistemaEntity sis
        where sis.esEliminado = false
    """)
    List<SistemasDTO> obtenerSistemasSinPaginar();

    @Modifying
    @Transactional
    @Query("""
        UPDATE SistemaEntity r
        SET r.esEliminado =  true,
        r.usuarioModificaId = :usuarioReg,
        r.fechaModificacion = CURRENT_TIMESTAMP
        WHERE r.id = :sistema
    """)
    int eliminarSistema(
        @Param("sistema") Integer sistema,
        @Param("usuarioReg") Integer usuarioReg
    );

    @Modifying
    @Transactional
    @Query("""
        UPDATE SistemaEntity s
        SET s.nombre = :nombre,
        s.descripcion = :descripcion,
        s.url = :url,
        s.orden = :orden,
        s.logo = :logo,
        s.esEliminado = :esEliminado,
        s.usuarioModificaId =:usuarioId,
        s.fechaModificacion = CURRENT_TIMESTAMP
        WHERE s.id = :id
    """)
    int editarSistema(
        @Param("id") Integer id,
        @Param("nombre") String nombre,
        @Param("descripcion") String descripcion,
        @Param("url") String url,
        @Param("orden") Integer orden,
        @Param("logo") String logo,
        @Param("usuarioId") Integer usuarioId,
        @Param("esEliminado") Boolean esEliminado
    );

    @Query("""
        SELECT CAST(ISNULL(MAX(sis.id), 0) AS int) + 1
        FROM SistemaEntity sis
    """)
    Integer obtenerUltimoIdSistema();
    @NonNull
    Optional<SistemaEntity>findById(@NonNull Integer id);


      @Query("""
                        SELECT 
                            1
                        FROM SistemaEntity e
                        WHERE e.esEliminado = false
                        AND (TRIM(LOWER(e.nombre)) = LOWER(:nombre))
                        AND (:id IS NULL OR e.id != :id)
                        """)
        List<Integer> existsSistema(
                        @Param("nombre") String nombre,
                        @Param("id") Integer id);






}