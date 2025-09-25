package org.core.otass.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.core.otass.application.dto.ServicioDTO;
import org.core.otass.application.dto.ServicioResponseDTO;
import org.core.otass.infrastructure.persistence.entity.ServicioEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaServicioRepository extends JpaRepository<ServicioEntity, Integer> {

    Optional<ServicioEntity> findByCodigo(String codigo);
    
     List<ServicioEntity> findByIdIn(List<Integer> ids);

    @Query("""
        SELECT new org.core.otass.application.dto.ServicioDTO(
            se.id as id,
            se.nombre as nombre,
            se.codigo as codigo
        )
        FROM ServicioEntity se
        JOIN se.tipoServicio ts
        WHERE se.esEliminado = false
        AND ts.id = :tipoServicioId
        ORDER BY se.nombre ASC
            """)
    List<ServicioDTO> obtenerServicioPorTipo(@Param("tipoServicioId") Integer tipoServicioId);

    @Query("""
        SELECT new org.core.otass.application.dto.ServicioResponseDTO(
            s.id,
            ts.id,
            ms.id,
            ms.nombre,
            s.nombre,
            s.codigo,
            s.descripcion,
            s.esEliminado,
            s.fechaCreacion,
            s.fechaModificacion
        )
        FROM ServicioEntity s
        JOIN s.tipoServicio ts
        LEFT JOIN s.modoServicio ms
        WHERE (:tipoServicioId IS NULL OR ts.id = :tipoServicioId)
        AND (:modoServicioId IS NULL OR ms.id = :modoServicioId)
        AND (:codigo IS NULL OR s.codigo = :codigo)
    """)
    Page<ServicioResponseDTO> buscarServiciosOpcionalPaginado(
        @Param("tipoServicioId") Integer tipoServicioId,
        @Param("modoServicioId") Integer modoServicioId,
        @Param("codigo") String codigo,
        Pageable pageable
    );
}
