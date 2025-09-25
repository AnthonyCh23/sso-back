package org.core.otass.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.core.otass.application.dto.PerfilPorUsuarioDTO;
import org.core.otass.infrastructure.persistence.entity.UsuarioPorPerfilEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.transaction.Transactional;

public interface JpaPerfilPorUsuarioRepository extends JpaRepository<UsuarioPorPerfilEntity, Integer>, JpaSpecificationExecutor<UsuarioPorPerfilEntity> {

    @Query("""
            SELECT new org.core.otass.application.dto.PerfilPorUsuarioDTO(
            per.id AS id, 
            per.nombre AS nombre,
            per.abreviatura AS abreviatura,
            per.descripcion AS descripcion,
            CASE WHEN uxp.perfilId IS NULL THEN false ELSE true END AS checked
            )
            FROM PerfilEntity per
            LEFT JOIN UsuarioPorPerfilEntity uxp ON per.id = uxp.perfilId AND uxp.esEliminado = false AND uxp.usuarioId = :usuarioId AND uxp.epsId = :epsId
            WHERE per.esEliminado = false
            AND per.epsId = :epsId
            AND per.sistemaId = :sistemaId
            """)
        List<PerfilPorUsuarioDTO> obtenerListaPerfilPorUsuario(
            @Param("usuarioId") Integer usuarioId,
            @Param("sistemaId") Integer sistemaId,
            @Param("epsId") Integer epsId
        );

    @Modifying
    @Transactional
    @Query("""
        UPDATE UsuarioPorPerfilEntity uxp
        SET uxp.esEliminado = true,
        uxp.usuarioModificaId = :usuarioRegistroId,
        uxp.fechaModificacion = CURRENT_TIMESTAMP
        WHERE uxp.usuarioId = :usuarioId
        AND uxp.sistemaId = :sistemaId
        AND uxp.epsId = :epsId
        """)
    int actualizarAsociacionPerfilPorUsuario(
        @Param("epsId") Integer epsId,
        @Param("usuarioId") Integer usuarioId,
        @Param("usuarioRegistroId") Integer usuarioRegistroId,
        @Param("sistemaId") Integer sistemaId
    );

    @Query("""
        SELECT new org.core.otass.application.dto.PerfilPorUsuarioDTO(
            uxp.perfilId AS id
        )
        FROM UsuarioPorPerfilEntity uxp
        WHERE uxp.esEliminado = false
        AND uxp.epsId = :epsId
        AND uxp.sistemaId = :sistemaId
        AND uxp.usuarioId = :usuarioId
    """)
    List<PerfilPorUsuarioDTO> obtenerAsociaciones (
        @Param("epsId") Integer epsId,
        @Param("sistemaId") Integer sistemaId,
        @Param("usuarioId") Integer usuarioId
    );

    Optional<List<UsuarioPorPerfilEntity>> findByEpsIdAndSistemaIdAndUsuarioIdAndEsEliminadoFalse(Integer epsId, Integer sistemaId, Integer usuarioId);
}