package org.core.otass.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.core.otass.application.dto.PerfilPorMenuResponseDTO;
import org.core.otass.infrastructure.persistence.entity.MenuPorPerfilEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.transaction.Transactional;

public interface JpaPerfilPorMenuRepository extends JpaRepository<MenuPorPerfilEntity, Integer>, JpaSpecificationExecutor<MenuPorPerfilEntity>{

    @Query("""
            SELECT new org.core.otass.application.dto.PerfilPorMenuResponseDTO(
            menu.id as menuId,
            menu.nombre as nombre,
            menu.orden as orden,
            menu.nivel as nivel,
            CASE WHEN menu.menuPadreId IS NULL THEN 0 ELSE menu.menuPadreId END AS menuPadreId,
            CASE WHEN mxp.perfilId IS NULL THEN false ELSE true END AS checked
            )
            FROM MenuEntity menu
            LEFT JOIN MenuPorPerfilEntity mxp ON mxp.menuId = menu.id AND mxp.sistemaId = :sistemaId AND mxp.perfilId = :perfilId AND mxp.esEliminado = false
            WHERE menu.sistemaId = :sistemaId
            AND menu.epsId =:epsId
            AND menu.esEliminado = false
            """)
        List<PerfilPorMenuResponseDTO> obtenerListaMenuPorPerfil(
            @Param("perfilId") Integer perfilId,
            @Param("sistemaId") Integer sistemaId,
            @Param("epsId") Integer epsId
        );

    @Modifying
    @Transactional
    @Query("""
            UPDATE MenuPorPerfilEntity mxp
            SET mxp.esEliminado = true,
            mxp.usuarioMod = :usuarioId,
            mxp.fechaModificacion = CURRENT_TIMESTAMP
            WHERE mxp.sistemaId = :sistemaId
            AND mxp.perfilId = :perfilId
            """)
        int actualizarEstadoAsociacionMenuPorPerfil(
            @Param("perfilId") Integer perfilId,
            @Param("sistemaId") Integer sistemaId,
            @Param("usuarioId") Integer usuarioId
        );

    Optional<List<MenuPorPerfilEntity>> findByPerfilIdAndSistemaIdAndEsEliminadoFalse(Integer perfilId, Integer sistemaId);
}