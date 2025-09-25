package org.core.otass.application.service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.core.otass.application.dto.alarmas.AlarmaCuadrillaDetalleRequestDTO;
import org.core.otass.application.dto.alarmas.AlarmaEjecutadaRequestDTO;
import org.core.otass.application.dto.alarmas.AlarmaMantenerRequestDTO;
import org.core.otass.application.dto.alarmas.AlarmaNotificacionRequestDTO;
import org.core.otass.application.dto.alarmas.AlarmaNotificacionRequestDTO.AlarmaNotificacionList;
import org.core.otass.application.dto.alarmas.AlarmaNotificacionResponseDTO;
import org.core.otass.application.dto.alarmas.AlarmaToListarCuadrillaRequestDTO;
import org.core.otass.application.dto.alarmas.AlarmaToListarCuadrillaResponseDTO;
import org.core.otass.application.dto.alarmas.AlarmasEnCuadrillaResponseDTO;
import org.core.otass.application.dto.alarmas.AlarmasEnOrdenesTrabajoResponseDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.domain.exception.FtpUploadException;
import org.core.otass.infrastructure.config.security.JwtAuthenticatedUser;
import org.core.otass.infrastructure.persistence.entity.AlarmaEjecutadaCuadrillaEntity;
import org.core.otass.infrastructure.persistence.entity.AlarmaEntity;
import org.core.otass.infrastructure.persistence.entity.CuadrillaOrdenEntity;
import org.core.otass.infrastructure.persistence.entity.MaestroEstadoEntity;
import org.core.otass.infrastructure.persistence.entity.OrdenTrabajoEntity;
import org.core.otass.infrastructure.persistence.entity.UsuarioEntity;
import org.core.otass.infrastructure.persistence.repository.JpaAlarmaEjecutadaCuadrillaRepository;
import org.core.otass.infrastructure.persistence.repository.JpaAlarmaRepository;
import org.core.otass.infrastructure.persistence.repository.JpaCuadrillaRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroEstadoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaOrdenTrabajoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaUsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlarmaEjecutadaCuadrillaService {

    @Value("${ftp.alarma.path}")
    private String alarmaFtpPath;
    private final JpaAlarmaEjecutadaCuadrillaRepository jpaAlarmaEjecutadaCuadrillaRepository;
    private final JpaMaestroEstadoRepository jpaMaestroEstadoRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final JpaCuadrillaRepository jpaCuadrillaRepository;
    private final JpaOrdenTrabajoRepository jpaOrdenTrabajoRepository;
    private final JpaAlarmaRepository jpaAlarmaRepository;
    private final FtpService ftpService;
    private final JpaUsuarioRepository usuarioRepository;

    public ResponseEntity<?> listarAlarmasPorCuadrillas(AlarmaToListarCuadrillaRequestDTO request) {

        LocalDateTime fechaDesde = null;
        LocalDateTime fechaHasta = null;
        if (request.getFechaInicio() != null) {
            fechaDesde = request.getFechaInicio().atStartOfDay(); // Convierte a LocalDateTime con hora 00:00:00
        }
        if (request.getFechaFin() != null) {
            fechaHasta = request.getFechaFin().atTime(23, 59, 59); // Convierte a LocalDateTime con hora 23:59:59
        }

        List<AlarmaToListarCuadrillaResponseDTO> cuadrillas = jpaAlarmaEjecutadaCuadrillaRepository
                .obtenerAlarmasPorCuadrillasNoCorregidas(request.getEpsId(), request.getTipoCuadrillaId(),
                        request.getCuadrillaId(), fechaDesde, fechaHasta);

        return ResponseEntity.ok(cuadrillas);
    }

    public ResponseEntity<?> listarAlarmasPorCuadrillasPaginacion(AlarmaToListarCuadrillaRequestDTO request) {

        LocalDateTime fechaDesde = null;
        LocalDateTime fechaHasta = null;
        if (request.getFechaInicio() != null) {
            fechaDesde = request.getFechaInicio().atStartOfDay(); // Convierte a LocalDateTime con hora 00:00:00
        }
        if (request.getFechaFin() != null) {
            fechaHasta = request.getFechaFin().atTime(23, 59, 59); // Convierte a LocalDateTime con hora 23:59:59
        }

        Pageable pageable = PageRequest.of(request.getPagina() - 1, request.getTamanioPagina()); // Spring empieza en 0

        Page<AlarmaToListarCuadrillaResponseDTO> pagina = jpaAlarmaEjecutadaCuadrillaRepository
                .obtenerAlarmasPorCuadrillasNoCorregidasPaginacion(request.getEpsId(), request.getTipoCuadrillaId(),
                        request.getCuadrillaId(), fechaDesde, fechaHasta, pageable);

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("datos", pagina.getContent());

        Map<String, Object> paginacion = new HashMap<>();
        paginacion.put(Constantes.PAGINA_ACTUAL, pagina.getNumber() + 1);
        paginacion.put(Constantes.POR_PAGINA, pagina.getSize());
        paginacion.put(Constantes.TOTAL_ITEMS, pagina.getTotalElements());
        paginacion.put("total_paginas", pagina.getTotalPages());
        paginacion.put(Constantes.TIENE_PAGINA_SIGUIENTE, pagina.hasNext());
        paginacion.put(Constantes.TIENE_PAGINA_ANTERIOR, pagina.hasPrevious());

        respuesta.put(Constantes.PAGINACION, paginacion);
        return ResponseEntity.ok(respuesta);
    }

    public ResponseEntity<?> listarAlarmasPorCuadrillasToNotificacion(AlarmaToListarCuadrillaRequestDTO request) {

        List<AlarmaNotificacionResponseDTO> cuadrillas = jpaAlarmaEjecutadaCuadrillaRepository
                .obtenerAlarmasPorCuadrillasPendiente(request.getEpsId());

        return ResponseEntity.ok(cuadrillas);
    }

    public ResponseEntity<?> actualizarEstado(AlarmaEjecutadaRequestDTO request, List<MultipartFile> archivosAdjuntos) {

        Integer idUsuario = JwtAuthenticatedUser.getIdUsuario();

        UsuarioEntity usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new EntityNotFoundException(Constantes.USUARIO_NO_ENCONTRADO));

        AlarmaEjecutadaCuadrillaEntity aEjecutadaCuadrillaEntity = jpaAlarmaEjecutadaCuadrillaRepository
                .findById(request.getAlarmaEjecutadaId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "No se encontró alarmaEjecutada con id : " + request.getAlarmaEjecutadaId()));

        MaestroEstadoEntity estado = jpaMaestroEstadoRepository
                .findByCodigoAndIdentificadorAndEpsIdAndEsEliminadoFalse(request.getCodigoEstado(),
                        request.getIdentificadorEstado(), request.getEpsId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "No se encontró estado con id : " + request.getAlarmaEjecutadaId()));

        aEjecutadaCuadrillaEntity.setEstado(estado);
        
        if (request.getAccionesCorrectivas() != null) {
            aEjecutadaCuadrillaEntity.setAccionesCorrectivas(request.getAccionesCorrectivas());
        }

        if(estado.getCodigo().trim().equals("0001")){
            aEjecutadaCuadrillaEntity.setUsuarioCorrectiva(usuario);
            aEjecutadaCuadrillaEntity.setFechaCorrecion(LocalDateTime.now());
        } else if(estado.getCodigo().trim().equals("0002")){
            aEjecutadaCuadrillaEntity.setUsuarioVisualiza(usuario);
            aEjecutadaCuadrillaEntity.setFechaVisualizacion(LocalDateTime.now());
        }

        aEjecutadaCuadrillaEntity.setFechaModificacion(LocalDateTime.now());
        jpaAlarmaEjecutadaCuadrillaRepository.save(aEjecutadaCuadrillaEntity);
        guardarAdjuntosAlarma(archivosAdjuntos, request.getEpsId(), request.getAlarmaEjecutadaId());
        return ResponseEntity.ok(Map.of(Constantes.MENSAJE_LABEL, "Estado de Alarma actualizada Correctamente"));
    }

    public ResponseEntity<?> enviarNotificacion(AlarmaNotificacionRequestDTO request) {

        try {
            for (AlarmaNotificacionList alarma : request.getListaNotificaciones()) {
                AlarmaEjecutadaCuadrillaEntity aEjecutadaCuadrillaEntity = new AlarmaEjecutadaCuadrillaEntity();

                CuadrillaOrdenEntity cuadrillaEntity = jpaCuadrillaRepository.findById(alarma.getCuadrillaId())
                        .orElseThrow(() -> new EntityNotFoundException(
                                "No se encontró Cuadrilla id: " + alarma.getCuadrillaId()));
                aEjecutadaCuadrillaEntity.setCuadrilla(cuadrillaEntity);

                if (alarma.getOrdenTrabajoId() != null) {
                    OrdenTrabajoEntity ordenTrabajoEntity = jpaOrdenTrabajoRepository
                            .findById(alarma.getOrdenTrabajoId())
                            .orElseThrow(() -> new EntityNotFoundException(
                                    "No se encontró orden trabajo id: " + alarma.getOrdenTrabajoId()));
                    aEjecutadaCuadrillaEntity.setOrdenTrabajo(ordenTrabajoEntity);
                }

                Optional<AlarmaEntity> alarmaEntityOpt = jpaAlarmaRepository.obtenerAlarmaPorCodigoYEps(
                        alarma.getCodigo(), request.getEpsId());

                if (alarmaEntityOpt.isEmpty()) {
                    continue;
                }

                aEjecutadaCuadrillaEntity.setAlarma(alarmaEntityOpt.get());
                LocalDateTime now = LocalDateTime.now();
                aEjecutadaCuadrillaEntity.setFechaCreacion(now);
                aEjecutadaCuadrillaEntity.setHoraActivacion(now);

                MaestroEstadoEntity estadoEntity = jpaMaestroEstadoRepository
                        .findByCodigoAndIdentificadorAndEpsIdAndEsEliminadoFalse("0003", "O005", request.getEpsId())
                        .orElseThrow(() -> new EntityNotFoundException(
                                "No se encontró estado para código: 0003, identificador: O005, epsId: "
                                        + request.getEpsId()));
                aEjecutadaCuadrillaEntity.setEstado(estadoEntity);
                aEjecutadaCuadrillaEntity.setMantenerPantalla(false);

                AlarmaEjecutadaCuadrillaEntity saved = jpaAlarmaEjecutadaCuadrillaRepository
                        .save(aEjecutadaCuadrillaEntity);

                AlarmaNotificacionResponseDTO response = AlarmaNotificacionResponseDTO.builder()
                        .alarmaNotificacionId(saved.getId())
                        .cuadrillaId(cuadrillaEntity.getId())
                        .rgbColor(saved.getCuadrilla().getColor().getRgb())
                        .icono(saved.getCuadrilla().getIcono().getNombre())
                        .cuadrilla(saved.getCuadrilla().getNombreCuadrilla())
                        .mensaje(saved.getAlarma().getNombre())
                        .hora(saved.getHoraActivacion())
                        .numeroOrden(saved.getOrdenTrabajo() != null ? saved.getOrdenTrabajo().getNumeroOrden() : null)
                        .build();

                messagingTemplate.convertAndSend("/topic/alarma", response);
            }

            return ResponseEntity.ok(Map.of(Constantes.MENSAJE_LABEL, "Alarmas enviadas"));

        } catch (Exception e) {
            log.error("Error al procesar notificaciones: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error al procesar las notificaciones: " + e.getMessage()));
        }
    }

    public ResponseEntity<?> obtenerAlarmasCuadrillasDetalle(AlarmaCuadrillaDetalleRequestDTO request) {
        List<AlarmasEnCuadrillaResponseDTO> alarmaCuadrillaDetalle = jpaAlarmaEjecutadaCuadrillaRepository
                .obtenerAlarmasCuadrillasDetalle(request.getCuadrillaId(), request.getEpsId());

        return ResponseEntity.ok(alarmaCuadrillaDetalle);
    }

    public ResponseEntity<?> obtenerAlarmasOrdenTrabajoDetalle(AlarmaCuadrillaDetalleRequestDTO request) {
        List<AlarmasEnOrdenesTrabajoResponseDTO> alarmaCuadrillaDetalle = jpaAlarmaEjecutadaCuadrillaRepository
                .obtenerAlarmasOrdenTrabajoDetalle(request.getCuadrillaId(), request.getEpsId());

        return ResponseEntity.ok(alarmaCuadrillaDetalle);
    }

    public ResponseEntity<?> mantenerAlarmaEnPantalla(AlarmaMantenerRequestDTO request) {

        AlarmaEjecutadaCuadrillaEntity alarmaEjecutadaCuadrillaEntity = jpaAlarmaEjecutadaCuadrillaRepository
                .findById(request.getAlarmaNotificacionId())
                .orElseThrow(() -> new EntityNotFoundException("No se encontró alarma ejecutada id : "));
        alarmaEjecutadaCuadrillaEntity.setMantenerPantalla(request.getMantenerPantalla());
        jpaAlarmaEjecutadaCuadrillaRepository.save(alarmaEjecutadaCuadrillaEntity);
        return ResponseEntity.ok(Map.of(Constantes.MENSAJE_LABEL, "Cambio de mantener pantalla efectuada"));
    }

    public void guardarAdjuntosAlarma(List<MultipartFile> archivos, Integer epsId, Integer alarmaEjecutadaCuadrillaId) {
        if (archivos == null || archivos.isEmpty())
            return;

        int correlativo = 1;
        for (MultipartFile archivo : archivos) {
            if (archivo == null || archivo.isEmpty())
                continue;
            try {
                String originalFilename = archivo.getOriginalFilename();
                String extension = Objects.requireNonNull(originalFilename)
                        .substring(originalFilename.lastIndexOf('.') + 1);
                String nombreFinal = String.format("%d%d%02d.%s", epsId, alarmaEjecutadaCuadrillaId, correlativo++,
                        extension);

                ftpService.uploadFile(alarmaFtpPath, nombreFinal, archivo.getInputStream());
                // Si luego se requiere guardar en BD, aquí puedes hacerlo
            } catch (IOException e) {
                log.error("Error subiendo archivo '{}' al FTP", archivo.getOriginalFilename(), e);
                throw new FtpUploadException("Error al subir archivo: " + archivo.getOriginalFilename(), e);
            }
        }
    }
}
