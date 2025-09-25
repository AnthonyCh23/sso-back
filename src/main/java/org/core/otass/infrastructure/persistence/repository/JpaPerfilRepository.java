package org.core.otass.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.core.otass.application.dto.PerfilListadoDTO;
import org.core.otass.infrastructure.persistence.entity.PerfilEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.transaction.Transactional;

public interface JpaPerfilRepository
                extends JpaRepository<PerfilEntity, Integer>, JpaSpecificationExecutor<PerfilEntity> {

        @Query("""
                        SELECT new org.core.otass.application.dto.PerfilListadoDTO(
                         per.id as perfilId,
                         per.nombre as nombrePerfil,
                         per.abreviatura as abreviaturaPerfil,
                         per.descripcion as descripcionPerfil,
                         per.sistemaId as sistemaId,
                         per.esEliminado as estado
                        )
                        FROM PerfilEntity per
                        WHERE per.epsId = :epsId
                        AND per.sistemaId = :sistemaId
                        AND (:nombre IS NULL OR TRIM(LOWER(per.nombre)) LIKE LOWER(CONCAT('%', :nombre, '%')))
                        AND (:estado IS NULL OR per.esEliminado = :estado)
                        """)
        Page<PerfilListadoDTO> obtenerlistaPerfiles(
                        @Param("epsId") Integer epsId,
                        @Param("sistemaId") Integer sistemaId,
                        @Param("nombre") String nombre,
                        @Param("estado") Boolean estado,
                        Pageable pageable);

        @Modifying
        @Transactional
        @Query("""
                        UPDATE PerfilEntity per
                        SET per.nombre = :nombre,
                        per.abreviatura = :abreviatura,
                        per.descripcion = :descripcion,
                        per.esEliminado = :estado,
                        per.sistemaId = :sistema,
                        per.nUsuMod = :usuario,
                        per.dFechaModificacion = CURRENT_TIMESTAMP
                        WHERE per.id = :perfilId
                        """)
        int editarPerfil(
                        @Param("perfilId") Integer perfilId,
                        @Param("nombre") String nombre,
                        @Param("abreviatura") String abreviatura,
                        @Param("descripcion") String descripcion,
                        @Param("estado") Boolean estado,
                        @Param("sistema") Integer sistema,
                        @Param("usuario") Integer usuario);

        @Modifying
        @Transactional
        @Query("""
                        UPDATE PerfilEntity per
                        SET per.esEliminado = true,
                        per.nUsuMod = :usuario,
                        per.dFechaModificacion = CURRENT_TIMESTAMP
                        WHERE per.id = :perfilId
                        """)
        int darBajaPerfil(
                        @Param("perfilId") Integer perfilId,
                        @Param("usuario") Integer usuario);

        Optional<PerfilEntity> findById(Integer id);

        @Query("""
                        SELECT
                            1
                        FROM PerfilEntity p
                        WHERE p.epsId = :epsId
                        AND p.sistemaId = :sistemaId
                        AND (TRIM(LOWER(p.nombre)) = LOWER(:nombre))
                        AND (p.esEliminado = false)
                        AND (:id IS NULL OR p.id != :id)
                        """)
        List<Integer> existsPerfil(
                        @Param("epsId") Integer epsId,
                        @Param("sistemaId") Integer sistemaId,
                        @Param("nombre") String nombre,
                        @Param("id") Integer id);

}