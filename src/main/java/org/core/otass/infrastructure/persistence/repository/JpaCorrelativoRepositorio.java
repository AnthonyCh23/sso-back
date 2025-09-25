package org.core.otass.infrastructure.persistence.repository;

import java.util.Optional;

import org.core.otass.infrastructure.persistence.entity.CorrelativoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaCorrelativoRepositorio extends JpaRepository<CorrelativoEntity, Integer>{

    Optional<CorrelativoEntity> findByEps_IdAndTipo_CodigoAndTipo_IdentificadorAndTipo_EsEliminadoFalse(Integer epsId,
        String codigo, String identificador); 
}
