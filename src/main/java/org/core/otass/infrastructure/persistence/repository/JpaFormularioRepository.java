package org.core.otass.infrastructure.persistence.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.core.otass.application.dto.FormularioListaResponseDTO;
import org.core.otass.application.dto.FormularioResponseDTO;
import org.core.otass.infrastructure.persistence.entity.FormularioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface JpaFormularioRepository extends JpaRepository<FormularioEntity, Integer> {

    @Query("""
        SELECT new org.core.otass.application.dto.FormularioResponseDTO(
            f.id,
            f.descripcion
        )
        FROM FormularioEntity f
        WHERE f.eps.id = :epsId
        AND f.esEliminado = false
            """)
    List<FormularioResponseDTO> findByEpsId(Integer epsId);

   @Query("""
            SELECT new org.core.otass.application.dto.FormularioListaResponseDTO(
                formu.id,
                formu.titulo,
                formu.version,
                formu.fechaCreacion,
                CONCAT(usu.nombre, ' ', usu.apellidoPaterno) as usuarioCreador,
                COUNT(DISTINCT fot.id),
                formu.codigo, 
                EXISTS (
                    SELECT ts FROM TipoServicioEntity ts
                    WHERE ts.formulario.id = formu.id AND ts.esEliminado = false
                ) AS estadoFormulario   
            )
            FROM FormularioEntity formu
            JOIN formu.usuarioRegistraId usu
            JOIN formu.eps eps
            LEFT JOIN FormularioOrdenTrabajoEntity fot ON fot.formulario.id = formu.id
            WHERE eps.id = :epsId
            AND (:fechaInicio IS NULL OR formu.fechaCreacion >= :fechaInicio)
            AND (:fechaFin IS NULL OR formu.fechaCreacion <= :fechaFin)
            AND (:usuarioId IS NULL OR usu.id = :usuarioId)
            AND formu.esEliminado = false
            GROUP BY formu.id, formu.titulo, formu.version, formu.fechaCreacion, usu.nombre, usu.apellidoPaterno, formu.codigo
            ORDER BY formu.fechaCreacion DESC
            """)
    Page<FormularioListaResponseDTO>findAllFormularioEpsPaginado(@Param("epsId")Integer epsId,
    @Param("fechaInicio") LocalDateTime fechaInicio, @Param("fechaFin") LocalDateTime fechaFin,
    @Param("usuarioId") Integer usuarioId, Pageable pageable);


    @Query("SELECT MAX(CAST(SUBSTRING(f.codigo, 2, 3) AS integer)) FROM FormularioEntity f")
    Integer obtenerUltimoNumeroCodigo();
}
