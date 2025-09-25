package org.core.otass.application.service;

import org.core.otass.domain.model.AuditoriaLog;
import org.core.otass.infrastructure.persistence.repository.JpaAuditoriaLogRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuditoriaLogService {

    private final JpaAuditoriaLogRepository logRepository;

    public void registrarLog(Integer epsId, String accion, String modulo, String actividad, Integer usuarioRegistraId) {
        AuditoriaLog log = new AuditoriaLog();
        log.setEpsId(epsId);
        log.setAccion(accion);
        log.setModulo(modulo);
        log.setActividad(actividad);
        log.setFechaFinalizacion(LocalDateTime.now());
        log.setUsuarioRegistraId(usuarioRegistraId);
        log.setFechaCreacion(LocalDateTime.now());

        logRepository.save(log);
    }
}