package org.core.otass.application.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.core.otass.application.dto.AuditoriaDatosDTO;
import org.core.otass.application.dto.ListaAuditoriaDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.infrastructure.config.security.JwtAuthenticatedUser;
import org.core.otass.infrastructure.persistence.entity.AuditoriaLogEntity;
import org.core.otass.infrastructure.persistence.entity.MaestroTipoEntity;
import org.core.otass.infrastructure.persistence.entity.UsuarioEntity;
import org.core.otass.infrastructure.persistence.repository.JpaLogAuditoriaAccionesRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroTipoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaUsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class LogAuditoriaAccionesService {
    private final JpaLogAuditoriaAccionesRepository auditoriaRepository;
    private final JpaMaestroTipoRepository maestroTipoRepository;
    private final JpaUsuarioRepository jpaUsuarioRepository;

    public List<ListaAuditoriaDTO> obtenerListaAuditoriaAcciones(Integer epsId,
            Integer accionId, Integer moduloId, LocalDate fechaInicio, LocalDate fechaFin, Integer usuarioId) {
        LocalDateTime fechaDesde = null;
        LocalDateTime fechaHasta = null;
        if (fechaInicio != null) {
            fechaDesde = fechaInicio.atStartOfDay(); // Convierte a LocalDateTime con hora 00:00:00
        }
        if (fechaFin != null) {
            fechaHasta = fechaFin.atTime(23, 59, 59); // Convierte a LocalDateTime con hora 23:59:59
        }
        return auditoriaRepository.findAllAuditoriaLogsDTO(epsId, accionId, moduloId, fechaDesde, fechaHasta,usuarioId);
    }


    public Page<ListaAuditoriaDTO> obtenerListaAuditoriaPaginado(Integer epsId,
            Integer accionId, Integer moduloId, LocalDate fechaInicio, LocalDate fechaFin, Integer usuarioId, Integer pagina, Integer tamanioPagina) {
        LocalDateTime fechaDesde = null;
        LocalDateTime fechaHasta = null;
        if (fechaInicio != null) {
            fechaDesde = fechaInicio.atStartOfDay(); // Convierte a LocalDateTime con hora 00:00:00
        }
        if (fechaFin != null) {
            fechaHasta = fechaFin.atTime(23, 59, 59); // Convierte a LocalDateTime con hora 23:59:59
        }
        Pageable pageable = PageRequest.of(pagina - 1, tamanioPagina);
        return auditoriaRepository.findAllAuditoriaLogsPaginadoDTO(epsId, accionId, moduloId, fechaDesde, fechaHasta,
                usuarioId, pageable);
    }


    public List<AuditoriaDatosDTO> obtenerListaAuditoriaAcciones(Integer idAuditoria) {
        return auditoriaRepository.findAuditoriaLogById(idAuditoria);
    }

    public void registrarAuditoria(
            Integer epsId,
            MaestroTipoEntity accion,
            MaestroTipoEntity modulo,
            String actividad,
            UsuarioEntity usuario, // <-- Cambiar aquí
            String ip,
            String imei,
            String navegador,
            String observacion,
            String valorAnterior,
            String valorNuevo) {

        AuditoriaLogEntity log = new AuditoriaLogEntity();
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

    
    public void registrarAuditoriaConTipoMaestro(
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

            MaestroTipoEntity modulo = maestroTipoRepository
                .findByEpsIdAndCodigoAndIdentificadorAndEsEliminadoFalse(epsId, moduloCodigo, Constantes.IDENTIFICADOR_MODULO)
                .orElseThrow(() -> new IllegalStateException("No se encontró el módulo"));

            MaestroTipoEntity accion = maestroTipoRepository
                .findByEpsIdAndCodigoAndIdentificadorAndEsEliminadoFalse(epsId, accionCodigo, Constantes.IDENTIFICADOR_ACCION)
                .orElseThrow(() -> new IllegalStateException("No se encontró la acción"));

            registrarAuditoria(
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
}
