package org.core.otass.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.core.otass.application.dto.RolListadoDTO;
import org.core.otass.infrastructure.persistence.entity.RolEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.transaction.Transactional;

public interface JpaRolRepository extends JpaRepository<RolEntity, Integer>, JpaSpecificationExecutor<RolEntity> {

        @Query("""
                        SELECT new org.core.otass.application.dto.RolListadoDTO(
                            ur.rolId as rolid,
                            r.nombre,
                            r.codigo,
                            r.descripcion,
                            ur.nActivo,
                            r.epsId,
                            r.sistemaId
                        )
                        FROM UsuarioRolEntity ur
                        JOIN RolEntity r ON r.id = ur.rolId
                        join UsuarioEntity u ON u.id=ur.usuarioId
                        WHERE r.esEliminado = false AND ur.esEliminado = false
                        AND u.esEliminado = false
                        AND (:id IS NULL OR u.id = :id)
                        """)
        List<RolListadoDTO> obtenerRolUsuario(@Param("id") Integer id);

        @Query("""
                            SELECT new org.core.otass.application.dto.RolListadoDTO(
                            r.id as rolid,
                            r.nombre,
                            r.codigo,
                            r.descripcion,
                            r.esEliminado as nActivo,
                            r.epsId,
                            r.sistemaId
                            )
                            FROM RolEntity r
                            WHERE (:epsId IS NULL OR r.epsId =: epsId)
                            AND (:sistemaId IS NULL OR r.sistemaId = :sistemaId)
                            AND (:nombre IS NULL OR TRIM(LOWER(r.nombre)) LIKE LOWER(CONCAT('%',:nombre, '%')))
                            AND (:estado IS NULL OR r.esEliminado = :estado)
                        """)
        Page<RolListadoDTO> obtenerListaRolPorEmpresa(
                        @Param("epsId") Integer epsId,
                        @Param("sistemaId") Integer sistemaId,
                        @Param("nombre") String nombre,
                        @Param("estado") Boolean estado,
                        Pageable pageable);

        @Modifying
        @Transactional
        @Query("""
                        UPDATE RolEntity r
                        SET r.nombre = :nombre,
                        r.codigo = :codigo,
                        r.descripcion = :descripcion,
                        r.esEliminado = :estado,
                        r.epsId =  :epsId,
                        r.usuarioModificaId = :usuarioId,
                        r.fechaModificacion = CURRENT_TIMESTAMP
                        WHERE r.id = :id
                        """)
        int editarRol(
                        @Param("id") Integer id,
                        @Param("nombre") String nombre,
                        @Param("codigo") String codigo,
                        @Param("descripcion") String descripcion,
                        @Param("usuarioId") Integer usuarioId,
                        @Param("epsId") Integer epsId,
                        @Param("estado") Boolean estado);

        @Modifying
        @Transactional
        @Query("""
                        UPDATE RolEntity r
                        SET r.esEliminado =  true,
                        r.usuarioModificaId = :usuarioId,
                        r.fechaModificacion = CURRENT_TIMESTAMP
                        WHERE r.id = :id
                        """)
        int eliminarRol(
                        @Param("id") Integer id,
                        @Param("usuarioId") Integer usuarioId);

        Optional<RolEntity> findById(Integer rolId);

        @Query("""
                        SELECT 
                            1
                        FROM RolEntity r
                        WHERE r.esEliminado = false
                        AND ( r.epsId = :epsId)
                        AND (r.sistemaId = :sistemaId)
                        AND (TRIM(LOWER(r.nombre)) = LOWER(:nombre))
                        AND (:id IS NULL OR r.id != :id)
                        """)
        List<Integer> existsRol(
                        @Param("epsId") Integer epsId,
                        @Param("sistemaId") Integer sistemaId,
                        @Param("nombre") String nombre,
                        @Param("id") Integer id);
}
