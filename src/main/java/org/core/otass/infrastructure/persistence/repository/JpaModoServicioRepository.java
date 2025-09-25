package org.core.otass.infrastructure.persistence.repository;
import java.util.List;

import org.core.otass.infrastructure.persistence.entity.ModoServicioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaModoServicioRepository extends JpaRepository<ModoServicioEntity, Integer> {
    List<ModoServicioEntity> findByEpsId(Integer epsId);
}
