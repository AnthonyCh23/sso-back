package org.core.otass.infrastructure.persistence.repository;

import org.core.otass.application.dto.CargoDTO;
import org.core.otass.application.dto.CargoMantenimientoDTO;
import org.core.otass.infrastructure.persistence.entity.CargoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface JpaCargoRepository extends JpaRepository<CargoEntity, Integer> {

    @Query("""
        SELECT new org.core.otass.application.dto.CargoDTO(
            c.id,
            c.cNombre,
            c.codigo,
            c.cDescripcion
        )
        FROM CargoEntity c
        JOIN c.eps e
        WHERE e.id = :epsId
        AND c.bEsEliminado = false
    """)
    List<CargoDTO> obtenerCargosPorEps(@Param("epsId") Integer epsId);

    @Query("""
        SELECT new org.core.otass.application.dto.CargoMantenimientoDTO(
            c.id,
            c.cNombre,
            c.codigo,
            c.cDescripcion,
            c.nCostoHH,
            c.bEsEliminado,
            c.eps.id
        )
        FROM CargoEntity c
        JOIN c.eps e
        WHERE e.id = :epsId
    """)
    List<CargoMantenimientoDTO> obtenerCargosMantenimientoPorEps(@Param("epsId") Integer epsId);

    @Query("""
        SELECT CAST(ISNULL(MAX(SUBSTRING(c.codigo, 1, LEN(c.codigo))), '0') AS int) + 1
        FROM CargoEntity c
        JOIN c.eps e
        WHERE e.id = :epsId
    """)
    Integer obtenerCodigoCargo(
        @Param("epsId") Integer epsId
    );

    @Query("""
        SELECT COUNT(1) AS existe
        FROM CargoEntity c
        JOIN c.eps e
        WHERE e.id = :epsId
        AND c.cNombre = :nombre
    """)
    Integer verificarExistenciaCargo(
        @Param("epsId") Integer epsId, @Param("nombre") String nombre
    );
}