package org.core.otass.infrastructure.controller;

import java.text.SimpleDateFormat;
import java.util.List;

import org.core.otass.application.dto.DatosCuadrillaAtendidoDTO;
import org.core.otass.application.dto.EventoMovilRequestDTO;
import org.core.otass.application.dto.MessageDTO;
import org.core.otass.application.service.HistorialEventoOrdenTrabajoService;
import org.core.otass.infrastructure.persistence.entity.HistorialEventoOrdenTrabajoEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/historial-eventos")
public class HistorialEventoOrdenTrabajoController {

    private final HistorialEventoOrdenTrabajoService service;

    @GetMapping("/obtener-eventos-orden-trabajo")   
    public ResponseEntity<?> obtenerEventosOrdenTrabajo(@RequestParam Integer ordenTrabajoId,
            @RequestParam Integer cuadrillaId, @RequestParam String identificador) {
        return ResponseEntity.ok(service.obtenerListaEventos(ordenTrabajoId, cuadrillaId, identificador));
    }


    @GetMapping("/cuadrilla")   
    public ResponseEntity<?> obtenerEventosOrdenTrabajoPorCuadrillas() {
        return ResponseEntity.ok(service.obtenerListaEventosOrdenesPorCuadrilla());
    }

    @GetMapping("/orden-trabajo/{idOrden}")
    public ResponseEntity<DatosCuadrillaAtendidoDTO> obtenerCuadrillaAtendida(
            @PathVariable("idOrden") Integer ordenTrabajoId) {
        DatosCuadrillaAtendidoDTO datos = service.obtenerDatosCuadrillaAtendido(ordenTrabajoId);
        return ResponseEntity.ok(datos);
    }

    @PostMapping("/registrar-marcacion-movil")
    @Operation(summary = "Registrar evento marcación móvil")
    @ApiResponse(responseCode = "200", description = "Evento registrado exitosamente")
    public ResponseEntity<?> registrarMarcacionMovil(
            @RequestPart("model") String model,
            @RequestPart(value = "evidencias", required = false) List<MultipartFile> evidencias) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            mapper.setDateFormat(new SimpleDateFormat("yyyy/MM/dd HH:mm:ss"));
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

            List<EventoMovilRequestDTO> requestList = mapper.readValue(model,
                    new TypeReference<List<EventoMovilRequestDTO>>() {
                    });

            for (EventoMovilRequestDTO request : requestList) {
                HistorialEventoOrdenTrabajoEntity registroGuardado = service.registrarHistorialEvento(request);

                service.procesarEvento(request);
                service.guardarEvidenciasSiExisten(evidencias, registroGuardado, request.getEpsId());
            }

            return ResponseEntity.ok(200);
        } catch (Exception e) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageDTO("Error al procesar el JSON de Historial Evento: " + e.getMessage()));
        }
    }

}
