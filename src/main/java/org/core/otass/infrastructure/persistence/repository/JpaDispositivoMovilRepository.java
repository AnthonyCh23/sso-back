package org.core.otass.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.core.otass.infrastructure.persistence.entity.DispositivoMovilEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaDispositivoMovilRepository extends JpaRepository<DispositivoMovilEntity, Integer> {
    Optional<DispositivoMovilEntity> findByIdAndEsEliminadoFalse(Integer id);
    List<DispositivoMovilEntity> findByEps_IdAndEsEliminadoFalse(Integer epsId);
    List<DispositivoMovilEntity> findByEps_IdAndEsEliminadoFalseAndEstado_Nombre(Integer epsId, String estadoNombre);
    boolean existsByImeiAndEsEliminadoFalse(String imei);
    boolean existsByImeiAndEsEliminadoFalseAndIdNot(String imei, Integer id);
    Optional<DispositivoMovilEntity> findByEps_IdAndNumeroTelefonoAndEsEliminadoFalse(Integer epsId, String numeroTelefono);

}
