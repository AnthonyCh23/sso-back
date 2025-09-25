package org.core.otass.infrastructure.controller;

import org.core.otass.application.dto.alarmas.AlarmaToActualizarRequestDTO;
import org.core.otass.application.dto.alarmas.AlarmaToCreateRequestDTO;
import org.core.otass.application.dto.alarmas.AlarmaToListRequestDTO;
import org.core.otass.application.dto.alarmas.AlarmaToVerRequestDTO;
import org.core.otass.application.service.AlarmaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/alarma")
@Tag(name = "Alarma", description = "Operaciones relacionadas con alarmas")
public class AlarmaController {

    private final AlarmaService alarmaService;

    @PostMapping("/ver")
    @Operation(summary = "Ver datos de alarma")
    public ResponseEntity<?> buscarAlarma(@RequestBody AlarmaToVerRequestDTO request) {
        return alarmaService.buscarAlarma(request);
    }

    @PostMapping("/listar")
    @Operation(summary = "Listar datos de alarmas")
    public ResponseEntity<?> listarAlarmas(@RequestBody AlarmaToListRequestDTO request) {
        return alarmaService.listarAlarmas(request);
    }

    
    @PostMapping("/listarPaginado")
    @Operation(summary = "Listar datos de alarmas")
    public ResponseEntity<?> listarAlarmasPaginacion(@RequestBody AlarmaToListRequestDTO request) {
        return alarmaService.listarAlarmasPaginacion(request);
    }

    @PostMapping("/crear")
    @Operation(summary = "Crea nueva alarma")
    public ResponseEntity<?> crearAlarma(@RequestBody AlarmaToCreateRequestDTO request) {
        return alarmaService.crearAlarma(request);
    }

    @PostMapping("/actualizar")
    @Operation(summary = "Actualizar alarma")
    public ResponseEntity<?> actualizarAlarma(@RequestBody AlarmaToActualizarRequestDTO request) {
        return alarmaService.actualizarAlarma(request);
    }
    
}
