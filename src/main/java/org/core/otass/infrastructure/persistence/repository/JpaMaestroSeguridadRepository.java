package org.core.otass.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.core.otass.application.dto.MaestroSeguridadResponseDTO;
import org.core.otass.infrastructure.persistence.entity.MaestroSeguridadEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.transaction.Transactional;

public interface JpaMaestroSeguridadRepository extends JpaRepository<MaestroSeguridadEntity, Integer>, JpaSpecificationExecutor<MaestroSeguridadEntity> {
    
    @Query("""
        SELECT new org.core.otass.application.dto.MaestroSeguridadResponseDTO(
            seg.maestroSeguridadId AS maestroSeguridadId,
            seg.sistemaId AS sistemaId,
            seg.item AS item,
            seg.codigo AS codigo,
            seg.nombre as nombre,
            seg.valor AS valor,
            seg.descripcion AS descripcion,
            seg.esEliminado AS esEliminado
        )
        FROM MaestroSeguridadEntity seg
        WHERE seg.epsId = :epsId
        AND seg.sistemaId = :sistemaId
        AND seg.item = :item
        AND (seg.codigo LIKE CONCAT('%', :codigo, '%') OR :codigo IS NULL)
        AND (seg.nombre LIKE CONCAT('%', :nombre, '%') OR :nombre IS NULL)
        AND (seg.descripcion LIKE CONCAT('%', :descripcion, '%') OR :descripcion IS NULL)
        AND (seg.valor LIKE CONCAT('%', :valor, '%') OR :valor IS NULL)
        AND (seg.esEliminado = :estado OR :estado IS NULL)
            """)
    Page<MaestroSeguridadResponseDTO> obtenerListaMaestroSeguridad(
        @Param("epsId") Integer epsId,
        @Param("sistemaId") Integer sistemaId,
        @Param("item") Integer item,
        @Param("codigo") String codigo,
        @Param("nombre") String nombre,
        @Param("descripcion") String descripcion,
        @Param("valor") String valor,
        @Param("estado") Boolean estado,
        Pageable pageable
    );

    @Query("""
        SELECT CAST(ISNULL(MAX(seg.codigo), 0) AS int) + 1
        FROM MaestroSeguridadEntity seg
        WHERE seg.epsId = :epsId 
        AND seg.sistemaId = :sistemaId
        AND seg.item = :item
            """)
    Integer obtenerCodigoSeguridad(
        @Param("epsId") Integer epsId,
        @Param("sistemaId") Integer sistemaId,
        @Param("item") Integer item
    );

    @Transactional
    @Modifying
    @Query("""
        UPDATE MaestroSeguridadEntity seg
        SET seg.nombre = :nombre,
        seg.valor = :valor,
        seg.descripcion = :descripcion,
        seg.esEliminado = :estado,
        seg.usuarioModificaId = :usuario,
        seg.fechaModifica = CURRENT_TIMESTAMP
        WHERE seg.maestroSeguridadId = :maestroSeguridadId
            """)
    Integer editarMaestroSeguridad(
        @Param("maestroSeguridadId") Integer maestroSeguridadId,
        @Param("nombre") String nombre,
        @Param("valor") String valor,
        @Param("descripcion") String descripcion,
        @Param("estado") Boolean estado,
        @Param("usuario") Integer usuario
    );

    @Transactional
    @Modifying
    @Query("""
        UPDATE MaestroSeguridadEntity seg
        SET seg.esEliminado = true,
        seg.usuarioModificaId = :usuario,
        seg.fechaModifica = CURRENT_TIMESTAMP
        WHERE seg.maestroSeguridadId = :maestroSeguridadId
        OR seg.item = :maestroSeguridadId
            """)
    Integer eliminarMaestroSeguridad (
        @Param("maestroSeguridadId") Integer maestroSeguridadId,
        @Param("usuario") Integer usuario
    );

    @Query("""
        SELECT new org.core.otass.application.dto.MaestroSeguridadResponseDTO(
            item.maestroSeguridadId AS maestroSeguridadId,
            item.sistemaId AS sistemaId,
            item.item AS item,
            item.codigo AS codigo,
            item.nombre as nombre,
            item.valor AS valor,
            item.descripcion AS descripcion
        )
        FROM MaestroSeguridadEntity seg
        INNER JOIN MaestroSeguridadEntity item ON item.item = seg.maestroSeguridadId AND item.esEliminado = false
        WHERE seg.sistemaId = :sistemaId
        AND seg.codigo = :codigoTabla
        AND (item.codigo = :codigoItem OR :codigoItem = '') 
        AND seg.esEliminado = false
            """)
    List<MaestroSeguridadResponseDTO> obtenerItemsMaestro(
        @Param("epsId") Integer epsId,
        @Param("sistemaId") Integer sistemaId,
        @Param("codigoTabla") String codigoTabla,
        @Param("codigoItem") String codigoItem
    );

    @Query("""
        SELECT CAST(COUNT(1) AS int)
        FROM MaestroSeguridadEntity seg
        WHERE seg.nombre = :nombreMaestro
        AND seg.epsId = :epsId
        AND seg.sistemaId = :sistemaId
        AND seg.item = :item
        AND (seg.maestroSeguridadId != :maestroId OR :maestroId = 0)
    """)
    Integer validarNombreMaestro(
        @Param("epsId") Integer epsId,
        @Param("sistemaId") Integer sistemaId,
        @Param("maestroId") Integer maestroId,
        @Param("item") Integer item,
        @Param("nombreMaestro") String nombreMaestro
    );

    Optional<MaestroSeguridadEntity> findByEpsIdAndSistemaIdAndItemAndCodigoAndEsEliminadoFalse(Integer epsId, Integer sistemaId, Integer item, String codigo);

    Optional<MaestroSeguridadEntity> findByMaestroSeguridadId(Integer maestroSeguridadId);
}
