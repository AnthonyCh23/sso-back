package org.core.otass.infrastructure.persistence.repository;

import org.core.otass.infrastructure.persistence.entity.AlternativaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaAlternativaRepository extends JpaRepository<AlternativaEntity, Integer> {

}
