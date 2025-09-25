package org.core.otass.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.core.otass.application.dto.PlacaDTO;
import org.core.otass.application.dto.PlacaResponseDTO;
import org.core.otass.infrastructure.persistence.entity.PlacaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaPlacaRepository extends JpaRepository<PlacaEntity, Integer> {

    @Query("""
        SELECT new org.core.otass.application.dto.PlacaDTO(
            pe.id as id,
            pe.codigo as codigo
        )
        FROM PlacaEntity pe
        JOIN pe.eps eps
        JOIN pe.tipoVehiculo tpv
        WHERE pe.esEliminado = false
        AND eps.id = :epsId
        AND tpv.id = :tipoVehiculoId
            """)
    List<PlacaDTO> obtenerPlacasPorTipoVehiculo(@Param("epsId") Integer epsId,
        @Param("tipoVehiculoId") Integer tipoVehiculoId);
    
    List<PlacaEntity> findByEps_IdAndEsEliminadoFalse(Integer epsId);

    Optional<PlacaEntity> findByIdAndEsEliminadoFalse(Integer id);
    
    @Query("""
            SELECT new org.core.otass.application.dto.PlacaResponseDTO(
                p.id,
                p.eps.id,
                p.codigo,
                p.tipoVehiculo.id,
                p.esEliminado,
                p.fechaCreacion,
                p.fechaModificacion
            )
            FROM PlacaEntity p
            WHERE (:epsId IS NULL OR p.eps.id = :epsId)
            AND (:codigo IS NULL OR p.codigo = :codigo)
            AND (:tipoVehiculoId IS NULL OR p.tipoVehiculo.id = :tipoVehiculoId)
        """)
        Page<PlacaResponseDTO> buscarPlacasOpcionalPaginado(
            @Param("epsId") Integer epsId,
            @Param("codigo") String codigo,
            @Param("tipoVehiculoId") Integer tipoVehiculoId,
            Pageable pageable
        );
}
