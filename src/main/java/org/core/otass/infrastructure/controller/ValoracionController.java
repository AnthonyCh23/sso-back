package org.core.otass.infrastructure.controller;


import org.core.otass.application.dto.valorizacion.ListarValorOrdenTrabajoRequestDTO;
import org.core.otass.application.dto.valorizacion.RegistrarValorDetalleDTO;
import org.core.otass.application.dto.valorizacion.ValoracionesDetalleRequestDTO;
import org.core.otass.application.service.ValorOrdenTrabajoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/valoracion")
@RequiredArgsConstructor
public class ValoracionController {

    private final ValorOrdenTrabajoService service;

    @PostMapping("/listarPaginado")
    @Operation(summary = "Lista valoraciones con filtro")
    public ResponseEntity<?> listarValoraciones(@RequestBody ListarValorOrdenTrabajoRequestDTO request) {
        return service.listarValorOrdenTrabajoConFiltro(request);
    }

    @PostMapping("/detalle/registrar")
    @Operation(summary = "Registra detalle de valoracion por numero orden")
    @ApiResponse(responseCode = "200", description = "Registra detalle de valoracion por numero orden")
    public ResponseEntity<?> registrarValoracionDetalle(@Valid @RequestBody RegistrarValorDetalleDTO request) {
        
        return service.registrarValoracionDetalle(request);
    }

    @PostMapping("/detalle/consultar")
    @Operation(summary = "Consulta detalle de valoracion por numero orden")
    @ApiResponse(responseCode = "200", description = "Consulta detalle de valoracion por numero orden")
    public ResponseEntity<?> consultarValoracionDetalle(@RequestBody ValoracionesDetalleRequestDTO request) {
        
        return service.consultarValoracionDetalle(request);
    }

    @PostMapping("/consultar/hijos/{id}")
    @Operation(summary = "Consulta ordenes hijas de valoracion")
    @ApiResponse(responseCode = "200", description = "Consulta ordenes hijas de valoracion")
    public ResponseEntity<?> consultarValoracionHijos(@PathVariable Integer id) {
        
        return service.consultarValoracionHijos(id);
    }

    @DeleteMapping("/detalle/eliminar/{id}")
    @Operation(summary = "Elimina detalle de valoracion por numero orden")
    @ApiResponse(responseCode = "200", description = "Elimina detalle de valoracion por numero orden")
    public ResponseEntity<?> eliminaValoracionDetalle(@PathVariable Integer id) {
        return service.eliminarDetalleValoracion(id);
    }

    @PostMapping("/cerrar/{id}")
    @Operation(summary = "Cerrar valoracion ")
    @ApiResponse(responseCode = "200", description = "Cerrar valoracion")
    public ResponseEntity<?> cerrarValoracion(@PathVariable Integer id) {
        return service.cerrarValoracion(id);
    }

}
