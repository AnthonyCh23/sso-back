package org.core.otass.application.service;


import java.time.LocalDate;
import java.time.LocalDateTime;

import org.core.otass.application.dto.LogAuditoriaSeguridadResponseDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.infrastructure.config.security.JwtAuthenticatedUser;
import org.core.otass.infrastructure.persistence.entity.AuditoriaSeguridadLogEntity;
import org.core.otass.infrastructure.persistence.entity.MaestroSeguridadEntity;
import org.core.otass.infrastructure.persistence.entity.UsuarioEntity;
import org.core.otass.infrastructure.persistence.repository.JpaLogAuditoriaSeguridadRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroSeguridadRepository;
import org.core.otass.infrastructure.persistence.repository.JpaUsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class LogAuditoriaSeguridadService {
 
    @Value("${sistema.seguridad.codigo}")
    private String codigoSistemaSeguridad;

    private final JpaLogAuditoriaSeguridadRepository auditoriaRepository;
    private final JpaMaestroSeguridadRepository maestroSeguridadRepository;
    private final JpaUsuarioRepository jpaUsuarioRepository;

    public void registrarAuditoriaSeguridad(
        Integer epsId,
        MaestroSeguridadEntity accion,
        MaestroSeguridadEntity modulo,
        String actividad,
        UsuarioEntity usuario,
        String ip,
        String imei,
        String navegador,
        String observacion,
        String valorAnterior,
        String valorNuevo
    ) {
        AuditoriaSeguridadLogEntity log = new AuditoriaSeguridadLogEntity();
        log.setEpsId(epsId);
        log.setAccion(accion);
        log.setModulo(modulo);
        log.setActividad(actividad);
        log.setFechaCreacion(LocalDateTime.now());
        log.setFechaFinalizacion(LocalDateTime.now());
        log.setUsuarioRegistra(usuario);
        log.setIp(ip);
        log.setImei(imei);
        log.setNavegador(navegador);
        log.setObservacion(observacion);
        log.setValorAnterior(valorAnterior);
        log.setValorNuevo(valorNuevo);

        auditoriaRepository.save(log);
    }

    public void registrarAuditoriaMaestroSeguridad(
        String moduloCodigo,
        String accionCodigo,
        String actividad,
        String observacion,
        String valorNuevo,
        String valorAnterior
    ) {
        try {
            UsuarioEntity usuario = new UsuarioEntity();
            Integer usuarioId = JwtAuthenticatedUser.getIdUsuario();
            Integer epsId = jpaUsuarioRepository.obtenerEpsIdPorUsuarioId(usuarioId).orElse(null);
            usuario.setId(usuarioId);
            usuario.setEpsId(epsId);

            Integer codigoSeguridad = Integer.parseInt(codigoSistemaSeguridad);

            MaestroSeguridadEntity tablaModulo = maestroSeguridadRepository
                .findByEpsIdAndSistemaIdAndItemAndCodigoAndEsEliminadoFalse(epsId, codigoSeguridad, 0, Constantes.IDENTIFICADOR_SEG_MODULO)
                .orElseThrow(() -> new IllegalStateException("No se encontró la tabla de módulos"));

            MaestroSeguridadEntity modulo = maestroSeguridadRepository
                .findByEpsIdAndSistemaIdAndItemAndCodigoAndEsEliminadoFalse(epsId, codigoSeguridad, tablaModulo.getMaestroSeguridadId(), moduloCodigo)
                .orElseThrow(() -> new IllegalStateException("No se encontró el módulo"));

            MaestroSeguridadEntity tablaAcciones = maestroSeguridadRepository
                .findByEpsIdAndSistemaIdAndItemAndCodigoAndEsEliminadoFalse(epsId, codigoSeguridad, 0, Constantes.IDENTIFICADOR_SEG_ACCION)
                .orElseThrow(() -> new IllegalStateException("No se encontró la tabla de acciones"));

            MaestroSeguridadEntity accion = maestroSeguridadRepository
                .findByEpsIdAndSistemaIdAndItemAndCodigoAndEsEliminadoFalse(epsId, codigoSeguridad, tablaAcciones.getMaestroSeguridadId(), accionCodigo)
                .orElseThrow(() -> new IllegalStateException("No se encontró la acción"));

            registrarAuditoriaSeguridad(
                epsId,
                accion,
                modulo,
                actividad, 
                usuario,
                JwtAuthenticatedUser.getIp(),
                JwtAuthenticatedUser.getImei(),
                JwtAuthenticatedUser.getNavegador(),
                observacion,
                valorAnterior,
                valorNuevo
            );

        } catch (Exception e) {
            log.error("Error al registrar auditoría: " + e.getMessage(), e);
        }
    }

    public Page<LogAuditoriaSeguridadResponseDTO> obtenerListaAuditoriaSeguridad(
        Integer epsId, 
        Integer moduloId, 
        Integer accionId, 
        LocalDate fechaInicio, 
        LocalDate fechaFin, 
        Integer usuarioId,
        Integer paginaActual,
        Integer itemsPorPagina
    ) {
        LocalDateTime fechaDesde = null;
        LocalDateTime fechaHasta = null;
        if (fechaInicio != null) {
            fechaDesde = fechaInicio.atStartOfDay();
        }
        if (fechaFin != null) {
            fechaHasta = fechaFin.atTime(23, 59, 59);
        }
        
        Pageable pageable = PageRequest.of(paginaActual - 1, itemsPorPagina);
        return auditoriaRepository.obtenerDatosAuditoriaSeguridad(
            epsId,
            moduloId,
            accionId,
            fechaDesde,
            fechaHasta,
            usuarioId,
            pageable
        );
    }
}
