package org.core.otass.infrastructure.persistence.repository;

import java.util.List;

import org.core.otass.infrastructure.persistence.entity.AdjuntoOrdenTrabajoCuadrillaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaAdjuntoOrdenTrabajoCuadrillaRepository extends JpaRepository<AdjuntoOrdenTrabajoCuadrillaEntity, Integer> {
    List<AdjuntoOrdenTrabajoCuadrillaEntity> findByOrdenTrabajo_IdAndCuadrilla_IdAndEsFilePadronFalse(Integer ordenTrabajoId, Integer cuadrillaId);
    List<AdjuntoOrdenTrabajoCuadrillaEntity> findByOrdenTrabajo_IdAndCuadrilla_IdAndEsFilePadronTrue(Integer ordenTrabajoId, Integer cuadrillaId);

    @Query("""
        SELECT COUNT(a)
        FROM AdjuntoOrdenTrabajoCuadrillaEntity a
        WHERE a.ordenTrabajo.id = :ordenId AND a.cuadrilla.id = :cuadrillaId
    """)
    int countByOrdenAndCuadrilla(@Param("ordenId") Integer ordenId, @Param("cuadrillaId") Integer cuadrillaId);

        @Query("""
        SELECT COUNT(a)
        FROM AdjuntoOrdenTrabajoCuadrillaEntity a
        WHERE a.ordenTrabajo.id = :ordenId 
    """)
    int countByOrden(@Param("ordenId") Integer ordenId);

    boolean existsByOrdenTrabajoIdAndCuadrillaIdAndNombreOriginalArchivo(Integer ordenId, Integer cuadrillaId, String nombreOriginalArchivo);


}
