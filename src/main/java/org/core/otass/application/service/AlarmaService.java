package org.core.otass.application.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.core.otass.application.dto.alarmas.AlarmaToActualizarRequestDTO;
import org.core.otass.application.dto.alarmas.AlarmaToCreateRequestDTO;
import org.core.otass.application.dto.alarmas.AlarmaToListRequestDTO;
import org.core.otass.application.dto.alarmas.AlarmaToListResponseDTO;
import org.core.otass.application.dto.alarmas.AlarmaToVerRequestDTO;
import org.core.otass.application.dto.alarmas.AlarmaToVerResponseDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.application.util.LogAuditoriaJson;
import org.core.otass.infrastructure.persistence.entity.AlarmaEntity;
import org.core.otass.infrastructure.persistence.entity.EpsEntity;
import org.core.otass.infrastructure.persistence.entity.EventoEntity;
import org.core.otass.infrastructure.persistence.entity.MaestroEstadoEntity;
import org.core.otass.infrastructure.persistence.entity.MaestroTipoEntity;
import org.core.otass.infrastructure.persistence.repository.JpaAlarmaRepository;
import org.core.otass.infrastructure.persistence.repository.JpaEpsRepository;
import org.core.otass.infrastructure.persistence.repository.JpaEventoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroEstadoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroTipoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlarmaService {

    private final JpaAlarmaRepository jpaAlarmaRepository;
    private final JpaEpsRepository jpaEpsRepository;
    private final JpaEventoRepository jpaEventoRepository;
    private final JpaMaestroTipoRepository jpaMaestroTipoRepository;
    private final LogAuditoriaAccionesService jpaAccionesService;
    private final JpaMaestroEstadoRepository jpaMaestroEstadoRepository;

    public ResponseEntity<AlarmaToVerResponseDTO> buscarAlarma(AlarmaToVerRequestDTO request) {
        AlarmaToVerResponseDTO alarmaEncontrada = jpaAlarmaRepository
                .obtenerAlarma(request.getEpsId(), request.getAlarmaId())
                .orElseThrow(() -> new EntityNotFoundException("No se encontró alarma con id : " + request.getAlarmaId()
                        + " con epsId: " + request.getEpsId()));

        return ResponseEntity.ok(alarmaEncontrada);
    }

    public ResponseEntity<List<AlarmaToListResponseDTO>> listarAlarmas(AlarmaToListRequestDTO request) {
        List<AlarmaToListResponseDTO> alarmas = jpaAlarmaRepository.obtenerAlarmasParaListado(request.getEpsId(),
                request.getTipoAlarmaId(), request.getEstadoId());
        return ResponseEntity.ok(alarmas);
    }

    
    public ResponseEntity<Map<String, Object>> listarAlarmasPaginacion(AlarmaToListRequestDTO request) {
        Pageable pageable = PageRequest.of(request.getPagina() - 1, request.getTamanioPagina()); // Spring empieza en 0

        Page<AlarmaToListResponseDTO> pagina = jpaAlarmaRepository.obtenerAlarmasParaListadoPaginacion(request.getEpsId(),
                request.getTipoAlarmaId(), request.getEstadoId(), pageable);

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

    public ResponseEntity<Map<String, String>> crearAlarma(AlarmaToCreateRequestDTO request) {

        String nombreAlarmaLimpio = request.getNombreAlarma().trim().toLowerCase();

        Optional<AlarmaEntity> alarmaExistente = jpaAlarmaRepository.findByNombreInternoAndEps_Id(nombreAlarmaLimpio, request.getEpsId());

        if (alarmaExistente.isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe una alarma con el nombre: " + nombreAlarmaLimpio);
        }

        AlarmaEntity alarmaEntity = new AlarmaEntity();
        alarmaEntity.setAccionesCorrectivas(request.getAccionesCorrectivas());
        alarmaEntity.setDescripcion(request.getDescripcion());
        alarmaEntity.setNombreInterno(nombreAlarmaLimpio);
        alarmaEntity.setNombre(request.getNombreAlarma());

        EpsEntity epsEntity = jpaEpsRepository.findById(request.getEpsId())
                .orElseThrow(() -> new EntityNotFoundException("No se encontró Eps con id : " + request.getEpsId()));
        alarmaEntity.setEps(epsEntity);

        EventoEntity eventoEntity = jpaEventoRepository.findById(request.getEventoId())
                .orElseThrow(
                        () -> new EntityNotFoundException("No se encontró Evento con id : " + request.getEventoId()));
        alarmaEntity.setEvento(eventoEntity);

        MaestroTipoEntity tipoAlarmaEntity = jpaMaestroTipoRepository.findById(request.getTipoAlarmaId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "No se encontró el tipo de alarma con id : " + request.getTipoAlarmaId()));
        alarmaEntity.setTipoAlarma(tipoAlarmaEntity);
        alarmaEntity.setFechaCreacion(LocalDateTime.now());
        jpaAlarmaRepository.save(alarmaEntity);

        return ResponseEntity.ok(Map.of(Constantes.MENSAJE_LABEL, "Alarma guardada satisfactoriamente"));

    }

    public ResponseEntity<Map<String, String>> actualizarAlarma(AlarmaToActualizarRequestDTO request) {

        AlarmaEntity alarmaEntity = jpaAlarmaRepository.findById(request.getAlarmaId())
                .orElseThrow(
                        () -> new EntityNotFoundException("No se encontró Alarma con id : " + request.getAlarmaId()));

        List<String> camposAuditoria = List.of("nombre", "descripcion", "accionesCorrectivas");

        String valorAnteriorJson = LogAuditoriaJson.extraerCamposComoJson(alarmaEntity, camposAuditoria);

        String nombreAlarmaLimpio = request.getNombreAlarma().trim().toLowerCase();

        Optional<AlarmaEntity> alarmaExistenteConMismoNombre = jpaAlarmaRepository.findByNombreInternoAndEps_Id(nombreAlarmaLimpio, request.getEpsId());
        
        if (alarmaExistenteConMismoNombre.isPresent()
                && !alarmaExistenteConMismoNombre.get().getId().equals(request.getAlarmaId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe una alarma con el nombre: " + nombreAlarmaLimpio);
        }

        alarmaEntity.setAccionesCorrectivas(request.getAccionesCorrectivas());
        alarmaEntity.setDescripcion(request.getDescripcion());
        alarmaEntity.setNombreInterno(nombreAlarmaLimpio);
        alarmaEntity.setNombre(request.getNombreAlarma());

        EventoEntity eventoEntity = jpaEventoRepository.findById(request.getEventoId())
                .orElseThrow(
                        () -> new EntityNotFoundException("No se encontró Evento con id : " + request.getEventoId()));
        alarmaEntity.setEvento(eventoEntity);

        MaestroTipoEntity tipoAlarmaEntity = jpaMaestroTipoRepository.findById(request.getTipoAlarmaId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "No se encontró el tipo de alarma con id : " + request.getTipoAlarmaId()));
        alarmaEntity.setTipoAlarma(tipoAlarmaEntity);

        String codigoEstado = "0002";
        String identificadorEstado = "O004";
        if (Boolean.TRUE.equals(request.getEstado())) {
                codigoEstado = "0001";
        }
        MaestroEstadoEntity estadoEntity = jpaMaestroEstadoRepository
                .findByCodigoAndIdentificadorAndEpsIdAndEsEliminadoFalse(codigoEstado,
                        identificadorEstado, request.getEpsId())
                .orElseThrow(() -> new EntityNotFoundException("No se encontró el estado de alarma "));
        alarmaEntity.setEstado(estadoEntity);
        // Capturar valores nuevos como JSON
        String valorNuevoJson = LogAuditoriaJson.extraerCamposComoJson(alarmaEntity, camposAuditoria);

        AlarmaEntity alarmaGuardada = jpaAlarmaRepository.save(alarmaEntity);

        // Registrar auditoría
        jpaAccionesService.registrarAuditoriaConTipoMaestro(
                Constantes.MODULO_GESTIONALARMAS,
                Constantes.ACCION_ACTUALIZACION,
                "Modificación " + alarmaGuardada.getNombre(),
                "", // campo específico modificado (opcional)
                valorNuevoJson,
                valorAnteriorJson);

        return ResponseEntity.ok(Map.of(Constantes.MENSAJE_LABEL, "Alarma actualizada satisfactoriamente"));

    }
 
}
