package org.core.otass.infrastructure.persistence.repository;

import java.util.Optional;

import org.core.otass.infrastructure.persistence.entity.PlantillaCorreoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaPlantillaCorreoRepository extends JpaRepository<PlantillaCorreoEntity, Integer> {
    Optional<PlantillaCorreoEntity> findByCodigoAndEps_IdAndEsEliminadoFalse(String codigo, Integer epsId); 
    Optional<PlantillaCorreoEntity> findByCodigoAndEps_IdAndTipoMensaje_IdAndEsEliminadoFalse(String codigo, Integer epsId, Integer tipoMensajeId);   
    Optional<PlantillaCorreoEntity> findByCodigoAndEsEliminadoFalse(String codigo);
}

