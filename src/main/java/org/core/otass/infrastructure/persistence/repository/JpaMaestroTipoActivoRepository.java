package org.core.otass.infrastructure.persistence.repository;

import java.util.List;

import org.core.otass.infrastructure.persistence.entity.MaestroTipoActivoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaMaestroTipoActivoRepository extends JpaRepository<MaestroTipoActivoEntity, Integer> {

    @Query("""
        SELECT m FROM MaestroTipoActivoEntity m
        WHERE m.identificador = '1'
        AND m.eps.id = :epsId
        AND (:tipoActivoId IS NULL OR m.id = :tipoActivoId)
        AND m.esEliminado = false
        """)
    List<MaestroTipoActivoEntity> findActivosPrincipalesByEpsId(Integer epsId,Integer tipoActivoId);

    @Query("""
        SELECT m FROM MaestroTipoActivoEntity m
        WHERE m.padre.id = :activoId
        AND m.identificador =:identificador
        AND m.esEliminado = false
        """)
    List<MaestroTipoActivoEntity> findTiposByActivoId(Integer activoId,String identificador);

    // Grupos principales (Material, Estado, Emplazamiento, Operatividad)
    @Query("""
        SELECT m FROM MaestroTipoActivoEntity m
        WHERE m.identificador = '2'
        AND m.eps.id = :epsId
        AND (m.esEliminado IS NULL OR m.esEliminado = false)
    """)
    List<MaestroTipoActivoEntity> findCatalogosTecnicosByEpsId(Integer epsId);

}
