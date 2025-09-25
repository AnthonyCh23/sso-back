package org.core.otass.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.core.otass.application.dto.ListaIconoDTO;
import org.core.otass.infrastructure.persistence.entity.IconoEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaIconoRepository extends JpaRepository<IconoEntity, Integer> {
    Optional<IconoEntity> findByIdAndEsEliminadoFalse(Integer id);
    Optional<IconoEntity> findFirstByNombreAndEsEliminadoFalse(String nombre);
    List<IconoEntity> findByEsEliminadoFalse();
    @Query("""
        SELECT new org.core.otass.application.dto.ListaIconoDTO(
            i.id,
            i.epsId,
            i.nombre,
            i.codigo,
            i.link,
            i.descripcion,
            i.esEliminado,
            i.fechaCreacion,
            i.fechaModificacion
        )
        FROM IconoEntity i
        WHERE (:epsId IS NULL OR i.epsId = :epsId)
        AND (:codigo IS NULL OR i.codigo = :codigo)
    """)
    Page<ListaIconoDTO> buscarIconosOpcionalPaginado(
        @Param("epsId") Integer epsId,
        @Param("codigo") String codigo,
        Pageable pageable
    );
}
