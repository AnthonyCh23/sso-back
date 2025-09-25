package org.core.otass.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.core.otass.application.dto.RolPorUsuarioResponseDTO;
import org.core.otass.infrastructure.persistence.entity.UsuarioRolEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.transaction.Transactional;

public interface JpaRolPorUsuarioRepository extends JpaRepository<UsuarioRolEntity, Integer>, JpaSpecificationExecutor<UsuarioRolEntity> {

    @Query("""
        SELECT new org.core.otass.application.dto.RolPorUsuarioResponseDTO(
            r.id AS id,
            r.nombre AS nombre,
            r.codigo AS abreviatura,
            CASE WHEN ur.rolId IS NULL THEN false ELSE true END AS checked,
            CASE WHEN ur.nActivo IS NULL THEN false ELSE ur.nActivo END AS activo,
            ur.usuarioId,
            r.descripcion,
            r.sistemaId
        )
        FROM RolEntity r
        LEFT JOIN UsuarioRolEntity ur ON r.id = ur.rolId AND ur.esEliminado = false AND ur.usuarioId = :usuarioId AND ur.sistemaId = :sistemaId
        WHERE r.esEliminado = false
        AND r.epsId = :epsId
        AND r.sistemaId = :sistemaId
    """)
    List<RolPorUsuarioResponseDTO> obtenerRolesPorUsuario(
        @Param("usuarioId") Integer usuarioId,
        @Param("sistemaId") Integer sistemaId,
        @Param("epsId") Integer epsId
    );

    @Modifying
    @Transactional
    @Query("""
            UPDATE UsuarioRolEntity r
            SET r.esEliminado = true,
            r.usuarioModificaId = :usuarioRegId,
            r.fechaModificacion = CURRENT_TIMESTAMP
            WHERE r.usuarioId = :usuarioId
            AND r.epsId = :epsId
            AND r.sistemaId = :sistemaId
            AND r.esEliminado = false
            """)
    int actualizarEstadoAsociacionRolPorUsaurio(
            @Param("usuarioId") Integer usuarioId,
            @Param("usuarioRegId") Integer usuarioRegId,
            @Param("sistemaId") Integer sistemaId,
            @Param("epsId") Integer epsId
        );

    @Modifying
    @Transactional
    @Query("""
        UPDATE UsuarioRolEntity r
        SET r.nActivo = :activo,
        r.usuarioModificaId = :usuarioRegId,
        r.fechaModificacion = CURRENT_TIMESTAMP
        WHERE r.usuarioId = :usuarioId
        AND r.sistemaId = :sistemaId
        AND r.rolId = :rolId
    """)
    int actualizarRolActivoPorUsaurio(
        @Param("usuarioId") Integer usuarioId,
        @Param("usuarioRegId") Integer usuarioRegId,
        @Param("rolId") Integer rolId,
        @Param("sistemaId") Integer sistemaId,
        @Param("activo") Boolean activo
    );

    @Query("""
        SELECT new org.core.otass.application.dto.RolPorUsuarioResponseDTO(
            r.id,
            r.nombre,
            r.codigo,
            CASE WHEN ur.rolId IS NULL THEN false ELSE true END,
            CASE WHEN ur.nActivo IS NULL THEN false ELSE ur.nActivo END,
            ur.usuarioId,
            r.descripcion,
            r.sistemaId
        )
        FROM RolEntity r
        JOIN UsuarioRolEntity ur ON r.id = ur.rolId
        AND ur.esEliminado = false
        AND ur.usuarioId = :usuarioId
        AND ur.sistemaId = :sistemaId
        WHERE r.esEliminado = false
    """)
    List<RolPorUsuarioResponseDTO> obtenerRolesPorUsuarioAsociados(
        @Param("usuarioId") Integer usuarioId,
        @Param("sistemaId") Integer sistemaId
    );

    Optional<List<UsuarioRolEntity>>findByEpsIdAndSistemaIdAndUsuarioIdAndEsEliminadoFalse(Integer epsId, Integer sistemaId, Integer usuario);
}
