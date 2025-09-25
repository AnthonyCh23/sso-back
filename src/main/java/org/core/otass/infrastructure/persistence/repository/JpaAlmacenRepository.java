package org.core.otass.infrastructure.persistence.repository;

import java.util.List;

import org.core.otass.infrastructure.persistence.entity.AlmacenEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaAlmacenRepository extends JpaRepository<AlmacenEntity, Integer> {

    Page<AlmacenEntity> findByEps_IdAndEsEliminadoFalse(Integer epsId, Pageable pageable);
    List<AlmacenEntity> findByEps_IdAndEsEliminadoFalse(Integer epsId);
    boolean existsByIdAndEps_IdAndEsEliminadoFalse(Integer id, Integer epsId);
}
