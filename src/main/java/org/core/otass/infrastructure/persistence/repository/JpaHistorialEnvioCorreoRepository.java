package org.core.otass.infrastructure.persistence.repository;

import org.core.otass.infrastructure.persistence.entity.HistorialEnvioCorreo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaHistorialEnvioCorreoRepository extends JpaRepository<HistorialEnvioCorreo, Long> {
    // Por ahora sin métodos custom, JpaRepository ya te da save(), findById(), etc.

    
}