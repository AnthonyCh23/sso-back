package org.core.otass.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.core.otass.application.dto.FormularioOrdenTrabajoDTO;
import org.core.otass.infrastructure.persistence.entity.FormularioEntity;
import org.core.otass.infrastructure.persistence.entity.FormularioOrdenTrabajoEntity;
import org.core.otass.infrastructure.persistence.entity.OrdenTrabajoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaFormularioOrdenTrabajoRepository extends JpaRepository<FormularioOrdenTrabajoEntity, Integer> {
    Optional<FormularioOrdenTrabajoEntity> findByOrdenTrabajoAndFormulario(OrdenTrabajoEntity orden, FormularioEntity formulario);
    Optional<FormularioOrdenTrabajoEntity> findByOrdenTrabajoIdAndFormularioId(Integer idOrdenTrabajo, Integer idFormulario);
    Optional<FormularioOrdenTrabajoEntity> findByOrdenTrabajo_Id(Integer ordenTrabajoId);
    @Query("""
            SELECT new org.core.otass.application.dto.FormularioOrdenTrabajoDTO(
                f.id,
                fo.ordenTrabajo.id,
                f.titulo,
                f.version,
                fo.fechaCreacion,
                fo.estado
            )
            FROM FormularioOrdenTrabajoEntity fo
            JOIN fo.formulario f
            WHERE fo.ordenTrabajo.id = :idOrdenTrabajo
            """)
    List<FormularioOrdenTrabajoDTO> findFormularioResponseByOrdenTrabajoId(@Param("idOrdenTrabajo") Integer idOrdenTrabajo);

     @Query("""
        SELECT fot FROM FormularioOrdenTrabajoEntity fot
        JOIN fot.ordenTrabajo ot
        JOIN ot.tipoServicio ts
        WHERE fot.formulario.id = :formularioId AND fot.estado = :estado AND ts.id = :tipoServicioId
    """)
    List<FormularioOrdenTrabajoEntity> buscarPorFormularioTipoEstado(@Param("formularioId") Integer formularioId,
                                                                    @Param("tipoServicioId") Integer tipoServicioId,
                                                                    @Param("estado") Integer estado);


    @Query("""
        SELECT fot FROM FormularioOrdenTrabajoEntity fot
        WHERE fot.formulario.id = :formularioId AND fot.estado = :estado
    """)
    List<FormularioOrdenTrabajoEntity> findByFormularioIdAndEstado(@Param("formularioId") Integer formularioId,
                                                                    @Param("estado") Integer estado);

}
