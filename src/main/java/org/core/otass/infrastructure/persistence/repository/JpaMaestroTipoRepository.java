package org.core.otass.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.core.otass.application.dto.MaestroTipoDTO;
import org.core.otass.application.dto.MaestroTipoResponseDTO;
import org.core.otass.infrastructure.persistence.entity.MaestroTipoEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaMaestroTipoRepository extends JpaRepository<MaestroTipoEntity, Integer> {

    @Query("""
            SELECT new org.core.otass.application.dto.MaestroTipoDTO(
                mt.id as id,
                mt.nombre as nombre,
                mt.codigo as codigo,
                ico.nombre as iconoNombre,
                ico.id as iconoId,
                col.nombre as nomColor,
                col.rgb as colorRgb
            )
            FROM MaestroTipoEntity mt
            LEFT JOIN mt.icono ico
            LEFT JOIN mt.colorId col
            WHERE mt.epsId = :epsId
            AND mt.identificador = :identificador
            AND mt.esEliminado = false
                """)
    List<MaestroTipoDTO> findByEpsIdAndIdentificadorAndEsEliminadoFalse(
            @Param("epsId") Integer epsId, @Param("identificador") String identificador);

    Optional<MaestroTipoEntity> findByEpsIdAndCodigoAndIdentificadorAndEsEliminadoFalse(Integer epsId, String codigo, String identificador);

    Optional<MaestroTipoEntity> findByIdAndEsEliminadoFalse(Integer id);

    @Query("""
    SELECT new org.core.otass.application.dto.MaestroTipoDTO(
        mt.id,
        mt.nombre,
        mt.codigo,
        ico.nombre,
        ico.id,
        col.nombre,
        col.rgb
    )
    FROM MaestroTipoEntity mt
    JOIN mt.icono ico
    LEFT JOIN mt.colorId col
    WHERE mt.esEliminado = false
      AND (:epsId IS NULL OR mt.epsId = :epsId)
      AND (:identificador IS NULL OR mt.identificador = :identificador)
      AND (:codigo IS NULL OR mt.codigo = :codigo)
    """)
    List<MaestroTipoDTO> buscarTiposOpcional(
        @Param("epsId") Integer epsId,
        @Param("identificador") String identificador,
        @Param("codigo") String codigo
    );

    Optional<MaestroTipoEntity> findByNombreAndEpsIdAndEsEliminadoFalse(String nombre, Integer epsId);

    @Query("""
    SELECT new org.core.otass.application.dto.MaestroTipoResponseDTO(
        mt.id,
        mt.epsId,
        mt.nombre,
        mt.codigo,
        mt.descripcion,
        mt.identificador,
        mt.esEliminado,
        mt.fechaCreacion,
        mt.fechaModificacion,
        ico.nombre,
        ico.id,
        col.id,
        col.nombre,
        col.rgb
    )
    FROM MaestroTipoEntity mt
    JOIN mt.icono ico
    LEFT JOIN mt.colorId col
    WHERE  (:epsId IS NULL OR mt.epsId = :epsId)
    AND (:identificador IS NULL OR mt.identificador = :identificador)
    AND (:codigo IS NULL OR mt.codigo = :codigo)
    """)
    Page<MaestroTipoResponseDTO> buscarTiposOpcionalPaginado(
        @Param("epsId") Integer epsId,
        @Param("identificador") String identificador,
        @Param("codigo") String codigo,
        Pageable pageable
    );
}
