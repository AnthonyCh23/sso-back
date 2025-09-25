package org.core.otass.infrastructure.persistence.repository;

import java.util.List;

import org.core.otass.application.dto.TipoCampoListaDTO;
import org.core.otass.infrastructure.persistence.entity.MaestroPreguntaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaMaestroPreguntaRepository extends JpaRepository<MaestroPreguntaEntity, Integer> {
    @Query("""
            SELECT new org.core.otass.application.dto.TipoCampoListaDTO(
                campo.id,
                campo.nombre,
                campo.codigo,
                campo.descripcion,
                pregunta.id,
                pregunta.nombre
            )
            FROM MaestroPreguntaEntity campo
            JOIN campo.campoTipoPregunta pregunta
            JOIN campo.epsId eps
            WHERE eps.id = :epsId
            AND campo.esEliminado = false
            """)
        List<TipoCampoListaDTO> listaTipoCampoPreguntaEps(@Param("epsId") Integer epsId);


}
