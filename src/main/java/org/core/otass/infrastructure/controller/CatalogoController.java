package org.core.otass.infrastructure.controller;

import org.core.otass.application.dto.MaestroTipoRequestDTO;
import org.core.otass.application.dto.ServicioRequestDTO;
import org.core.otass.application.service.CatalogoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/catalogo")
@Tag(name = "Catálogo", description = "Operaciones relacionadas a catálogos")
public class CatalogoController {

    private final CatalogoService service;

    @PostMapping("/maestro-tipos")
    @Operation(summary = "Listar datos en maestro de tipos")
    public ResponseEntity<?> obtenerMaestroTipos(
            @RequestBody MaestroTipoRequestDTO request) {
        return ResponseEntity.ok(service.obtenerMaestroTipos(request.getEpsId(), request.getIdentificador()));
    }

    @PostMapping("/servicios")
    @Operation(summary = "Listar servicios por tipo de servicio")
    public ResponseEntity<?> obtenerServicios(
            @RequestBody ServicioRequestDTO request) {
        return ResponseEntity.ok(service.obtenerServicios(request.getTipoServicioId()));
    }

    @PostMapping("/maestro-estados")
    @Operation(summary = "Listar datos en maestro de estados")
    public ResponseEntity<?> obtenerMaestroEstados(
            @RequestBody MaestroTipoRequestDTO request) {
        return ResponseEntity.ok(service.obtenerMaestroEstados(request.getEpsId(), request.getIdentificador()));
    }

    @PostMapping("/maestro-estados-asignacion")
    @Operation(summary = "Listar datos en maestro de estados para asignacion y reasignacion")
    public ResponseEntity<?> obtenerMaestroEstadosAsignacion(
            @RequestBody MaestroTipoRequestDTO request) {
        return ResponseEntity.ok(service.obtenerMaestroEstadosAsignacion(request.getEpsId(), request.getIdentificador()));
    }

    @GetMapping("/tipo-servicios")
    @Operation(summary = "Listar tipos de servicios por EPS")
    public ResponseEntity<?> obtenerTipoServiciosPorEps(@RequestParam("epsId") Integer epsId) {
        return ResponseEntity.ok(service.obtenerTipoServiciosPorEps(epsId));
    }

    @GetMapping("/maestro-estados/buscar")
    @Operation(summary = "Listar estados maestros de forma opcional")
    public ResponseEntity<?> buscarMaestroEstadosOpcional(
        @RequestParam(required = false) Integer epsId,
        @RequestParam(required = false) String identificador,
        @RequestParam(required = false) String codigo
    ) {
         return ResponseEntity.ok(service.buscarMaestroEstadosOpcional(epsId, identificador, codigo));
    }

    @GetMapping("/maestro-tipos/buscar")
    @Operation(summary = "Buscar datos en maestro de tipos con filtros opcionales")
    public ResponseEntity<?> buscarMaestroTiposOpcional(
       @RequestParam(required = false) Integer epsId,
       @RequestParam(required = false) String identificador,
       @RequestParam(required = false) String codigo
    ) {
        return ResponseEntity.ok(service.buscarMaestroTiposOpcional(epsId, identificador, codigo));
    }

}
