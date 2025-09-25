package org.core.otass.infrastructure.controller;

import org.core.otass.application.dto.MaestroSeguridadRequestDTO;
import org.core.otass.application.service.MaestroSeguridadService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;




@RestController
@RequestMapping("/api/maestroSeguridad")
@RequiredArgsConstructor
@Tag(name = "MaestroSeguridad", description = "Operaciones realizadas con el maestro de seguridad")
public class MaestroSeguridadController {
    
    private final MaestroSeguridadService service;

    @PostMapping("/listarMaestroSeguridad")
    @Operation(summary = "Listar maestros", description = "Obtener registros de la tabla Maestro Seguridad.")
    @ApiResponse(responseCode = "200", description = "Registros obtenidos satisfactoriamente")
    public ResponseEntity<?> obtenerListaMaestroSeguridad(@RequestBody MaestroSeguridadRequestDTO request) {
        return ResponseEntity.ok(service.obtenerListaMaestroSeguridad(request));
    }

    @PostMapping("/registrarMaestroSeguridad")
    public ResponseEntity<?> registrarMaestroSeguridad(@RequestBody MaestroSeguridadRequestDTO request) {
        return ResponseEntity.ok(service.registrarMaestroSeguridad(request));
    }
    
    @PostMapping("/editarMaestroSeguridad")
    public ResponseEntity<?> editarMaestroSeguridad(@RequestBody MaestroSeguridadRequestDTO request) {
        return ResponseEntity.ok(service.editarMaestroSeguridad(request));
    }

    @PostMapping("/eliminarMaestroSeguridad")
    public ResponseEntity<?> postMethodName(@RequestBody MaestroSeguridadRequestDTO request) {
        return ResponseEntity.ok(service.eliminarMaestroSeguridad(request));
    }

    @GetMapping("/obtenerItemsMaestroSeg")
    public ResponseEntity<?> obtenerItemMaestroSeg(@RequestParam Integer epsId, @RequestParam Integer sistemaId, @RequestParam String codigoTabla, @RequestParam String codigoItem) {
        return ResponseEntity.ok(service.obtenerItemsMaestro(epsId, sistemaId, codigoTabla, codigoItem));
    }

    @GetMapping("/validar-maestro")
    public Boolean validarMaestro(@RequestParam Integer epsId, @RequestParam Integer sistemaId, @RequestParam Integer maestroId, @RequestParam Integer item, @RequestParam String nombreMaestro) {
        return service.validarMaestro(epsId, sistemaId, maestroId, item, nombreMaestro);
    }
}
