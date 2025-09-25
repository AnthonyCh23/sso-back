package org.core.otass.infrastructure.persistence.repository;

import org.core.otass.infrastructure.persistence.entity.MovimientoAlmacenEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaMovimientoAlmacenRepository extends JpaRepository<MovimientoAlmacenEntity, Integer> {
    @Query("""
        SELECT m 
        FROM MovimientoAlmacenEntity m
        WHERE m.eps.id = :epsId
        AND (:numeroMovAlm IS NULL OR m.numeroMovimientoAlmacen LIKE %:numeroMovAlm%)
        AND (:codigoTipoMovimiento IS NULL OR m.tipoMovimiento.codigo = :codigoTipoMovimiento)
        AND (:almacenId IS NULL OR m.almacen.id = :almacenId)
    """)
    Page<MovimientoAlmacenEntity> listarPorEps(
        @Param("epsId") Integer epsId,
        @Param("numeroMovAlm") String numeroMovAlm,
        @Param("codigoTipoMovimiento") String codigoTipoMovimiento, 
        @Param("almacenId") Integer almacenId,
        Pageable pageable
    );
}
