package org.core.otass.infrastructure.controller;

import java.util.List;

import org.core.otass.application.dto.MessageDTO;
import org.core.otass.application.dto.alarmas.AlarmaCuadrillaDetalleRequestDTO;
import org.core.otass.application.dto.alarmas.AlarmaEjecutadaRequestDTO;
import org.core.otass.application.dto.alarmas.AlarmaMantenerRequestDTO;
import org.core.otass.application.dto.alarmas.AlarmaNotificacionRequestDTO;
import org.core.otass.application.dto.alarmas.AlarmaToListarCuadrillaRequestDTO;
import org.core.otass.application.service.AlarmaEjecutadaCuadrillaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/alarmaEjecutadaCuadrilla")
@Tag(name = "AlarmaEjecutadaCuadrilla", description = "Operaciones relacionadas con alarmas ejecutadas por cuadrillas")
public class AlarmaEjecutadaCuadrillaController {
    
    private final AlarmaEjecutadaCuadrillaService alarmaEjecutadaCuadrillaService;
    
    @PostMapping("/listar/cuadrilla")
    @Operation(summary = "Listar alarmas por cuadrillas")
    public ResponseEntity<?> listarAlarmasPorCuadrillas(@RequestBody AlarmaToListarCuadrillaRequestDTO request) {
        return alarmaEjecutadaCuadrillaService.listarAlarmasPorCuadrillas(request);
    }

    @PostMapping("/listar/cuadrillaPaginado")
    @Operation(summary = "Listar alarmas por cuadrillas")
    public ResponseEntity<?> listarAlarmasPorCuadrillasPaginacion(@RequestBody AlarmaToListarCuadrillaRequestDTO request) {
        return alarmaEjecutadaCuadrillaService.listarAlarmasPorCuadrillasPaginacion(request);
    }

    @PostMapping("/enviar-notificacion")
    @Operation(summary = "Enviar notificacion de alarma")
    public ResponseEntity<?> enviarNotificacion(@Valid @RequestBody AlarmaNotificacionRequestDTO request) {
        return alarmaEjecutadaCuadrillaService.enviarNotificacion(request);
    }

    
    @PostMapping("/notificacion/listar")
    @Operation(summary = "Listar notificaciones de alarma")
    public ResponseEntity<?> listarAlarmasPorCuadrillasToNotificacion(@RequestBody AlarmaToListarCuadrillaRequestDTO request) {
        return alarmaEjecutadaCuadrillaService.listarAlarmasPorCuadrillasToNotificacion(request);
    }

    
    @PostMapping(value = "/actualizar/estado", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Actualiza estado de notificacion de alarma con adjuntos")
    public ResponseEntity<?> actualizarEstado(
        @RequestPart("request") String requestJson,
        @RequestPart(value = "archivosAdjuntos", required = false) List<MultipartFile> archivosAdjuntos
    ) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            AlarmaEjecutadaRequestDTO request = mapper.readValue(requestJson, AlarmaEjecutadaRequestDTO.class);

            return alarmaEjecutadaCuadrillaService.actualizarEstado(request, archivosAdjuntos);
        } catch (Exception e) {
            log.error("Error al procesar actualizarEstado: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(new MessageDTO("Error al actualizar el estado de la alarma."));
        }
    }

     
    @PostMapping("/listar/alarma/cuadrilla-detalle")
    @Operation(summary = "Listar detalle de alarma Cuadrilla")
    public ResponseEntity<?> obtenerAlarmasCuadrillasDetalle(@RequestBody AlarmaCuadrillaDetalleRequestDTO request) {
        return alarmaEjecutadaCuadrillaService.obtenerAlarmasCuadrillasDetalle(request);
    }


    @PostMapping("/listar/alarma/orden-detalle")
    @Operation(summary = "Listar detalle de Orden de trabajo")
    public ResponseEntity<?> obtenerAlarmasOrdenTrabajoDetalle(@RequestBody AlarmaCuadrillaDetalleRequestDTO request) {
        return alarmaEjecutadaCuadrillaService.obtenerAlarmasOrdenTrabajoDetalle(request);
    }
    
    @PostMapping("/mantener")
    @Operation(summary = "Mantener alarma en pantalla")
    public ResponseEntity<?> mantenerAlarmaEnPantalla(@RequestBody AlarmaMantenerRequestDTO request) {
        return alarmaEjecutadaCuadrillaService.mantenerAlarmaEnPantalla(request);
    }
    
}
