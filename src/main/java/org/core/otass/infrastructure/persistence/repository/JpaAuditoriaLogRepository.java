package org.core.otass.infrastructure.persistence.repository;

import org.core.otass.domain.model.AuditoriaLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaAuditoriaLogRepository extends JpaRepository<AuditoriaLog, Integer> {
}