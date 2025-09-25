package org.core.otass.infrastructure.persistence.repository;

import java.util.List;

import org.core.otass.application.dto.MiembroCuadrillaDTO;
import org.core.otass.infrastructure.persistence.entity.PersonalCuadrillaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaPersonalCuadrillaRepository extends JpaRepository<PersonalCuadrillaEntity, Integer> {

    List<PersonalCuadrillaEntity> findByCuadrilla_IdAndEsEliminadoFalse(Integer cuadrillaId);

    List<PersonalCuadrillaEntity> findByCuadrilla_Id(Integer cuadrillaId);

    @Query("""
        SELECT new org.core.otass.application.dto.MiembroCuadrillaDTO(
            p.id,
            CONCAT(p.primerNombre, ' ', COALESCE(p.segundoNombre, ''), ' ', p.apellidoPaterno, ' ', p.apellidoMaterno),
            p.numeroTelefono,
            p.correoNotificacion,
            p.esResponsableCuadrilla
        )
        FROM PersonalCuadrillaEntity pc
        JOIN pc.personal p
        WHERE pc.cuadrilla.id = :cuadrillaId
        AND pc.esEliminado = false
        AND p.esEliminado = false
    """)
    List<MiembroCuadrillaDTO> obtenerMiembrosPorCuadrilla(@Param("cuadrillaId") Integer cuadrillaId);

}
