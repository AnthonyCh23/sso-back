package org.core.otass.infrastructure.controller;

import java.time.LocalDateTime;

import org.core.otass.application.dto.ApiResponseDTO;
import org.core.otass.application.dto.MessageDTO;
import org.core.otass.application.dto.UbicacionCuadrillaDTO;
import org.core.otass.application.dto.UbicacionCuadrillaRequestDTO;
import org.core.otass.application.dto.ubicacion.UbicacionesGpsRequestDTO;
import org.core.otass.application.service.UbicacionGpsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ubicaciones-cuadrilla")
@Tag(name = "Ubicación Gps", description = "Operaciones relacionadas a la ubicación de cuadrillas")
public class UbicacionGpsController {

    private final UbicacionGpsService service;

    @PostMapping
    @Operation(summary = "Listar ubicaciones de cuadrillas por EPS")
    public ResponseEntity<?> obtenerUbicaciones(@RequestBody UbicacionCuadrillaRequestDTO request) {
        return ResponseEntity.ok(service.obtenerUbicaciones(request.getEpsId()));
    }

    @GetMapping("/{epsId}/{cuadrillaId}")
    @Operation(summary = "Obtener ubicación de cuadrilla por EPS y cuadrilla")
    public ResponseEntity<?> obtenerUbicacion(@PathVariable Integer epsId, @PathVariable Integer cuadrillaId) {
        UbicacionCuadrillaDTO ubicacion = service.obtenerUbicacion(epsId, cuadrillaId);
        if (ubicacion != null) {
            var response = new ApiResponseDTO<>(LocalDateTime.now(), 200, "OK", ubicacion);
            return ResponseEntity.ok(response);
        } else {
            var response = new ApiResponseDTO<>(LocalDateTime.now(), 204, "SIN_RESULTADOS", null);
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping("/registrar")
    @Operation(summary = "Registrar nuevas ubicaciones GPS")
    public ResponseEntity<?> registrarUbicaciones(@RequestBody UbicacionesGpsRequestDTO request) {
        service.registrarUbicaciones(request);
        MessageDTO response = new MessageDTO("Ubicaciones registradas correctamente");
        return ResponseEntity.ok(response);
    }
 
}
