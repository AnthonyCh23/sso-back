package org.core.otass.infrastructure.persistence.repository;

import java.util.List;

import org.core.otass.infrastructure.persistence.entity.AdjuntoRespuestaPreguntaFormularioEntity;
import org.core.otass.infrastructure.persistence.entity.RespuestaFormularioEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaAdjuntoRespuestaPreguntaFormularioRepository extends JpaRepository<AdjuntoRespuestaPreguntaFormularioEntity, Integer> {
    
    List<AdjuntoRespuestaPreguntaFormularioEntity> findByRespuestaFormularioAndEsEliminadoFalse(RespuestaFormularioEntity respuestaFormulario);
    List<AdjuntoRespuestaPreguntaFormularioEntity> findByRespuestaFormularioInAndEsEliminadoFalse(List<RespuestaFormularioEntity> respuestas);

}
