package org.core.otass.infrastructure.persistence.repository;
import org.core.otass.infrastructure.persistence.entity.PreguntaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaPreguntaRepository extends JpaRepository<PreguntaEntity, Integer> {

}
