package org.core.otass.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.core.otass.application.dto.MenuListadoDTO;
import org.core.otass.infrastructure.persistence.entity.MenuEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.transaction.Transactional;

public interface JpaMenuRepository extends JpaRepository<MenuEntity, Integer>, JpaSpecificationExecutor<MenuEntity> {

    @Query("""
        SELECT new org.core.otass.application.dto.MenuListadoDTO(
            child.id,
            child.esCabecera,
            child.nombre,
            child.icono,
            CASE WHEN child.esCabecera = TRUE THEN '' ELSE child.url END,
            parent.id as menuPadreId,
            COALESCE(parent.nombre, '') as grupo,
            child.orden,
            child.nivel,
            child.esEliminado as estado,
            child.epsId
        )
        FROM MenuEntity child
        LEFT JOIN child.menuPadre parent 
        JOIN child.menuporPerfil mp  
        JOIN UsuarioPorPerfilEntity up ON up.perfilId = mp.perfilId
        JOIN PerfilEntity pe ON pe.id = up.perfilId AND pe.esEliminado = false
        WHERE (:epsId = 0 OR child.epsId = :epsId)
        AND (:sistemaId = 0 OR child.sistemaId = :sistemaId)
        AND (up.usuarioId = :usuarioId) 
        AND up.esEliminado = false              
        AND child.esEliminado = false
        AND mp.esEliminado = false
        ORDER BY child.nivel ASC, child.orden ASC
    """)
    List<MenuListadoDTO> obtenerMenusPorEmpresaYSistemaporPerfil(
        @Param("epsId") Integer epsId,
        @Param("sistemaId") Integer sistemaId,
        @Param("usuarioId") Integer usuarioId
    );

    @Query("""
        SELECT new org.core.otass.application.dto.MenuListadoDTO(
            M.id as id,
            M.nombre as nombre,
            M.menuPadreId as menuPadreId
        )
        FROM MenuEntity M
        WHERE M.esEliminado = false
        AND (:epsId = 0 OR M.epsId = :epsId)
        AND (:sistemaId = 0 OR M.sistemaId = :sistemaId)
    """)
    List<MenuListadoDTO> obtenerGruposPorEmpresaYSistema(
        @Param("epsId") Integer epsId,
        @Param("sistemaId") Integer sistemaId
    );

    @Modifying
    @Transactional
    @Query("""
        UPDATE MenuEntity M
        SET M.nombre = :nombre,
            M.icono = :icono,
            M.url = :url,
            M.menuPadreId = :menuPadreId,
            M.orden = :orden,
            M.nivel =:nivel,
            M.fechaModificacion = CURRENT_TIMESTAMP,
            M.esCabecera = :esCabecera
        WHERE M.id = :id
    """)
    int editarMenu(
        @Param("id") Integer id,
        @Param("nombre") String nombre,
        @Param("icono") String icono,
        @Param("url") String url,
        @Param("menuPadreId") Integer menuPadreId,
        @Param("orden") Integer orden,
        @Param("nivel") Integer nivel,
        @Param("esCabecera") Boolean esCabecera
    );

    @Modifying
    @Transactional
    @Query("""
        UPDATE MenuEntity M
        SET M.esEliminado = true,
            M.fechaModificacion = CURRENT_TIMESTAMP
        WHERE M.id = :id
    """)
    int eliminarMenu(
        @Param("id") Integer id
    );

    @Query("""
        SELECT new org.core.otass.application.dto.MenuListadoDTO(
            M.id as id,
            M.nombre as nombre,
            M.icono as icono,
            M.url as url,
            M.menuPadreId as menuPadreId,
            M.orden as orden,
            M.nivel as nivel,
            M.esEliminado as estado,
            M.epsId as epsId
        )
        FROM MenuEntity M
        WHERE M.esEliminado = false
        AND M.epsId = :epsId
        AND M.sistemaId = :sistemaId
        AND M.menuPadreId = :menuPadreId
    """)
    List<MenuListadoDTO> obtenerSubmenus(Integer epsId, Integer sistemaId, Integer menuPadreId);

    @Query("""
        SELECT new org.core.otass.application.dto.MenuListadoDTO(
            M.id as id,
            M.nombre as nombre,
            M.icono as icono,
            M.url as url,
            M.menuPadreId as menuPadreId,
            M.orden as orden,
            M.nivel as nivel,
            M.esEliminado as estado,
            M.epsId as epsId
        )
        FROM MenuEntity M
        WHERE M.esEliminado = false
        AND M.orden >= :orden
        AND (:menuPadreId IS NULL OR M.menuPadreId = :menuPadreId)
        AND M.nivel = :nivel
        AND M.epsId = :epsId
        AND M.sistemaId = :sistemaId
        ORDER BY M.orden ASC
    """)
    List<MenuListadoDTO> listarMenusDeOrdenMayor(
        Integer orden, 
        Integer menuPadreId, 
        Integer nivel, 
        Integer epsId,
        Integer sistemaId
    );

    @Query("""
        SELECT COALESCE(MAX(m.orden), 0)
        FROM MenuEntity m
        WHERE m.epsId = :epsId
        AND m.sistemaId = :sistemaId
        AND (:menuPadreId IS NULL OR m.menuPadreId = :menuPadreId)
        AND m.nivel = :nivel
        AND m.esEliminado = false
    """)
    Integer obtenerOrdenMaximo(
        @Param("epsId") Integer epsId,
        @Param("sistemaId") Integer sistemaId,
        @Param("menuPadreId") Integer menuPadreId,
        @Param("nivel") Integer nivel
    );

    @Query(value = """
        WITH MenuJerarquia AS (
            SELECT
            M.nMenuId,
            M.cNombre,
            M.cIcono,
            M.nMenuParentId,
            M.nOrden,
            M.nNivel,
            M.bEsCabecera,
            CAST(FORMAT(M.nOrden, '000') + ' ' + M.cNombre AS VARCHAR(150)) AS RutaCompleta,
            M.cUrl,
            CAST('' AS VARCHAR(150)) AS grupo,
            M.nEpsId,
            M.nSistemaId,
            M.bEsEliminado as estado
            FROM Menu M
            WHERE M.nMenuParentId IS NULL
            AND M.bEsEliminado = 0

            UNION ALL
                
            SELECT
            H.nMenuId,
            H.cNombre,
            H.cIcono,
            H.nMenuParentId,
            H.nOrden,
            H.nNivel,
            H.bEsCabecera,
            CAST(MJ.RutaCompleta + ' > ' + FORMAT(H.nOrden, '000') + ' ' + H.cNombre AS VARCHAR(150)),
            H.cUrl,
            MJ.cNombre AS grupo,
            H.nEpsId,
            H.nSistemaId,
            H.bEsEliminado as estado
            FROM Menu H
            INNER JOIN MenuJerarquia MJ ON H.nMenuParentId = MJ.nMenuId
            WHERE H.bEsEliminado = 0
        )

        SELECT
        nMenuId AS id,
        bEsCabecera AS esCabecera,
        cNombre AS nombre,
        cIcono AS icono,
        IIF(bEsCabecera = 1, '', cUrl) as url,
        nMenuParentId AS menuPadreId,
        grupo,
        nOrden AS orden,
        nNivel AS nivel,
        estado,
        nEpsId AS epsId
        FROM MenuJerarquia
        WHERE (:menuPadreId IS NULL OR nMenuId = :menuPadreId OR nMenuParentId = :menuPadreId)
        AND (:epsId = 0 OR nEpsId = :epsId)
        AND (:sistemaId = 0 OR nSistemaId = :sistemaId)
        AND (:orden = 0 OR nOrden = :orden)
        AND ((:nombre IS NULL OR TRIM(LOWER(cNombre)) LIKE LOWER(CONCAT('%',:nombre, '%'))))
        ORDER BY RutaCompleta, nOrden
    """,
    countQuery = """
        WITH MenuJerarquia AS (
            SELECT
            M.nMenuId,
            M.cNombre,
            M.cIcono,
            M.nMenuParentId,
            M.nOrden,
            M.nNivel,
            M.bEsCabecera,
            CAST(FORMAT(M.nOrden, '000') + ' ' + M.cNombre AS VARCHAR(150)) AS RutaCompleta,
            M.cUrl,
            CAST('' AS VARCHAR(150)) AS grupo,
            M.nEpsId,
            M.nSistemaId,
            M.bEsEliminado as estado
            FROM Menu M
            WHERE M.nMenuParentId IS NULL
            AND M.bEsEliminado = 0

            UNION ALL
                
            SELECT
            H.nMenuId,
            H.cNombre,
            H.cIcono,
            H.nMenuParentId,
            H.nOrden,
            H.nNivel,
            H.bEsCabecera,
            CAST(MJ.RutaCompleta + ' > ' + FORMAT(H.nOrden, '000') + ' ' + H.cNombre AS VARCHAR(150)),
            H.cUrl,
            MJ.cNombre AS grupo,
            H.nEpsId,
            H.nSistemaId,
            H.bEsEliminado as estado
            FROM Menu H
            INNER JOIN MenuJerarquia MJ ON H.nMenuParentId = MJ.nMenuId
            WHERE H.bEsEliminado = 0
        )

        SELECT
        COUNT(1)
        FROM MenuJerarquia
        WHERE (:menuPadreId IS NULL OR nMenuId = :menuPadreId OR nMenuParentId = :menuPadreId)
        AND (:epsId = 0 OR nEpsId = :epsId)
        AND (:sistemaId = 0 OR nSistemaId = :sistemaId)
        AND (:orden = 0 OR nOrden = :orden)
        AND ((:nombre IS NULL OR TRIM(LOWER(cNombre)) LIKE LOWER(CONCAT('%',:nombre, '%'))))
    """,
    nativeQuery = true)
    Page<MenuListadoDTO> obtenerMenus(
        @Param("epsId") Integer epsId,
        @Param("menuPadreId") Integer menuPadreId,
        @Param("orden") Integer orden,
        @Param("nombre") String nombre,
        @Param("sistemaId") Integer sistemaId,
        Pageable pageable
    );
    
    Optional<MenuEntity> findByIdAndEsEliminadoFalse(Integer menuId);

    @Query("""
                        SELECT 
                            1
                        FROM MenuEntity m
                        WHERE m.esEliminado = false
                        AND ( m.epsId = :epsId)
                        AND (m.sistemaId = :sistemaId)
                        AND (TRIM(LOWER(m.nombre)) = LOWER(:nombre))
                        AND (:menuId IS NULL OR m.id != :menuId)
                        """)
        List<Integer> existsMenu(
                        @Param("epsId") Integer epsId,
                        @Param("sistemaId") Integer sistemaId,
                        @Param("nombre") String nombre,
                        @Param("menuId") Integer menuId);



}
