package org.core.otass.infrastructure.controller;

import org.core.otass.application.dto.UbigeoDetalleDTO;
import org.core.otass.application.dto.UbigeoRequestDTO;
import org.core.otass.application.service.UbigeoService;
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
@RequestMapping("/api/ubigeo")
@Tag(name = "Ubigeo", description = "Operaciones relacionadas a ubigeo")
public class UbigeoController {

    private final UbigeoService service;

    @GetMapping("/departamentos")
    @Operation(summary = "Listar departamentos")
    public ResponseEntity<?> listarDepartamentos() {
        return ResponseEntity.ok(service.listarDepartamentos());
    }

    @PostMapping("/provincias")
    @Operation(summary = "Listar provincias por departamento")
    public ResponseEntity<?> listarProvincias(@RequestBody UbigeoRequestDTO request) {
        return ResponseEntity.ok(service.listarProvinciasPorDepartamento(request.getUbigeoId()));
    }

    @PostMapping("/distritos")
    @Operation(summary = "Listar distritos por provincia")
    public ResponseEntity<?> listarDistritos(@RequestBody UbigeoRequestDTO request) {
        return ResponseEntity.ok(service.listarDistritosPorProvincia(request.getUbigeoId()));
    }

    @GetMapping("/detalle/{codigo}")
    @Operation(summary = "Obtener detalle de ubigeo")
    public ResponseEntity<UbigeoDetalleDTO> obtenerDetalleUbigeo(@PathVariable String codigo) {
        UbigeoDetalleDTO dto = service.obtenerDetalleUbigeo(codigo);
        return ResponseEntity.ok(dto);
    }
    
}
