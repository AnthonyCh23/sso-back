package org.core.otass.infrastructure.persistence.repository;

import java.util.List;

import org.core.otass.application.dto.mantenimiento.ProgramacionResponseDTO;
import org.core.otass.infrastructure.persistence.entity.ProgramacionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.transaction.Transactional;

@Transactional
public interface JpaProgramacionRepository extends JpaRepository<ProgramacionEntity, Integer> {
    List<ProgramacionEntity> findByMantenimiento_Id(Integer mantenimientoId);

    @Query("""
        SELECT new org.core.otass.application.dto.mantenimiento.ProgramacionResponseDTO(
            p.id,
            p.direccion,
            p.fechaInicio,
            p.fechaFin,
            p.numeroOrdenTrabajo,
            p.placaId,
            p.cuadrillaId
        )
        FROM ProgramacionEntity p
        JOIN p.mantenimiento m
        WHERE m.eps.id = :epsId
        AND (:anio IS NULL OR m.anio = :anio)
        AND (:accesorioId IS NULL OR m.accesorioId = :accesorioId)
        AND (:accesorioCodigo IS NULL OR m.accesorioCodigo = :accesorioCodigo)
    """)
    List<ProgramacionResponseDTO> buscarProgramacionesPorFiltros(
        @Param("epsId") Integer epsId,
        @Param("anio") Integer anio,
        @Param("accesorioId") Integer accesorioId,
        @Param("accesorioCodigo") String accesorioCodigo
    );

}
