package org.core.otass.infrastructure.persistence.repository;

import java.util.List;

import org.core.otass.application.dto.EpsPorUsuarioListadoDTO;
import org.core.otass.infrastructure.persistence.entity.EpsEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
public interface JpaEpsxUsuarioRepository extends JpaRepository<EpsEntity, Integer>, JpaSpecificationExecutor<EpsEntity> {

        @Query("""
            SELECT distinct new org.core.otass.application.dto.EpsPorUsuarioListadoDTO(
             e.nombre as nombre,
             e.id as nEpsId,
             e.logo as logo,
             e.logoMini as logoMini,
             e.imagen as imagen,
             e.paleta as paleta
            )
            FROM EpsEntity e 
            join SistemaUsuarioEntity su ON su.epsId = e.id
            join UsuarioEntity u ON su.usuarioId = u.id  
            WHERE u.esEliminado = false
            AND su.esEliminado = false
            AND e.esEliminado = false
            AND (:usuarioId IS NULL OR u.id = :usuarioId)
            """)

    List<EpsPorUsuarioListadoDTO> obtenerListaEpsPorUsuario(@Param("usuarioId") int usuarioId );
}
