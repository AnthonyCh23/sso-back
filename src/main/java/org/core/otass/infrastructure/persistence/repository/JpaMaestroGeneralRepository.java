package org.core.otass.infrastructure.persistence.repository;

import org.core.otass.domain.model.MaestroGeneral;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface JpaMaestroGeneralRepository extends JpaRepository<MaestroGeneral, Integer> {
    Optional<MaestroGeneral> findByEpsIdAndItemAndCodigoAndEsEliminado(Integer epsId, Integer item, String codigo, Boolean esEliminado);
    List<MaestroGeneral> findByEpsIdAndCodigoAndEsEliminado(Integer epsId, String codigo, Boolean esEliminado);
    
    @Query("SELECT m FROM MaestroGeneral m " +
           "WHERE m.epsId = :epsId " +
           "AND m.codigo = 'P03' " +
           "AND m.tipoDato = 'color' " +
           "AND m.grupo = 'color_prioridad_incidente' " +
           "AND m.esEliminado = false " +
           "ORDER BY m.item")
    List<MaestroGeneral> obtenerRangosPrioridad(@Param("epsId") Integer epsId);

}