package org.core.otass.infrastructure.persistence.repository;
import org.core.otass.infrastructure.persistence.entity.SeccionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaSeccionRepository extends JpaRepository<SeccionEntity, Integer> {
    
}