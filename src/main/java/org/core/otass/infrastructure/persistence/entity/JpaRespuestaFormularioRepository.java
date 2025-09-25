package org.core.otass.infrastructure.persistence.entity;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaRespuestaFormularioRepository extends JpaRepository<RespuestaFormularioEntity, Integer> {
    List<RespuestaFormularioEntity> findByOrdenTrabajoAndFormulario(OrdenTrabajoEntity orden, FormularioEntity formulario);

    List<RespuestaFormularioEntity> findByOrdenTrabajoIdAndFormularioIdAndEsEliminadoFalse(Integer idOrdenTrabajo, Integer idFormulario);
}
