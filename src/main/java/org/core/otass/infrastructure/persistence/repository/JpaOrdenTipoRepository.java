package org.core.otass.infrastructure.persistence.repository;

import java.util.List;

import org.core.otass.application.dto.OrdenTipoListaDTO;
import org.core.otass.infrastructure.persistence.entity.OrdenTipoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface JpaOrdenTipoRepository extends JpaRepository<OrdenTipoEntity, Integer>{

    @Query("""
        SELECT new org.core.otass.application.dto.OrdenTipoListaDTO(
            ote.id,
            ote.nombre
        )
        FROM OrdenTipoEntity ote
        WHERE ote.esEliminado = false
        AND ote.identificador = '1'
            """)
    List<OrdenTipoListaDTO> obtenerTiposOrdenes();
    
}
