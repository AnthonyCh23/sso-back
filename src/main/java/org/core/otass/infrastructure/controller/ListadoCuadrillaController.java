package org.core.otass.infrastructure.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.core.otass.application.dto.CuadrillaListadoFiltroRequestDTO;
import org.core.otass.application.dto.ListaCalendarioCuadrillaDTO;
import org.core.otass.application.dto.ListadoCuadrillaDTO;
import org.core.otass.application.dto.ListadoCuadrillaPersonalDTO;
import org.core.otass.application.dto.ListadoCuadrillaSimpleDTO;
import org.core.otass.application.dto.mantenimiento.ListarMantenimientoCuadrillaDTO;
import org.core.otass.application.dto.mantenimiento.MantenimientoCuadrillaFiltroRequestDTO;
import org.core.otass.application.service.ListadoCuadrillaService;
import org.core.otass.application.util.Constantes;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Page;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cuadrilla")
@Tag(name = "Cuadrilla", description = "Operaciones relacionadas con el listado de cuadrillas")
public class ListadoCuadrillaController {

    private final ListadoCuadrillaService service;


    @GetMapping("/listado-simple/{epsId}")
    @Operation(summary = "Obtiene el listado simple de cuadrillas por EPS")
    @ApiResponse(responseCode = "200", description = "Listado simple de cuadrillas obtenido correctamente")
    public ResponseEntity<?> obtenerListadoCuadrillaSimple(@PathVariable Integer epsId) {
        List<ListadoCuadrillaSimpleDTO> listadoCuadrilla = service.obtenerListadoCuadrillasSimple(epsId);
        return ResponseEntity.ok(listadoCuadrilla);
    }
    @GetMapping("/listado/{epsId}")
    @Operation(summary = "Obtiene el listado de cuadrillas por EPS")
    @ApiResponse(responseCode = "200", description = "Listado de cuadrillas obtenido correctamente")
    public ResponseEntity<?> obtenerListadoCuadrilla(@PathVariable Integer epsId) {
        List<ListadoCuadrillaDTO> listadoCuadrilla = service.obtenerListadoCuadrillas(epsId);
        return ResponseEntity.ok(listadoCuadrilla);
    }

    
    @PostMapping("/listar")
    @Operation(summary = "Obtiene el listado de cuadrillas por EPS")
    @ApiResponse(responseCode = "200", description = "Listado de cuadrillas obtenido correctamente")
    public ResponseEntity<?> obtenerListadoCuadrilla(@RequestBody CuadrillaListadoFiltroRequestDTO request) {
        List<ListadoCuadrillaPersonalDTO> listadoCuadrilla = service.listarPorFiltros(request);
        return ResponseEntity.ok(listadoCuadrilla);
    }

    @PostMapping("/listarPaginado")
    @Operation(summary = "Obtiene el listado de cuadrillas por EPS")
    @ApiResponse(responseCode = "200", description = "Listado de cuadrillas obtenido correctamente")
    public ResponseEntity<?> obtenerListadoCuadrillaPaginado(@RequestBody CuadrillaListadoFiltroRequestDTO request) {
        Page<ListadoCuadrillaDTO> listadoCuadrilla = service.listarPorFiltrosPaginado(request);
        
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("datos", listadoCuadrilla.getContent()); 
        
        Map<String, Object> paginacion = new HashMap<>();
        paginacion.put(Constantes.PAGINA_ACTUAL, listadoCuadrilla.getNumber());
        paginacion.put(Constantes.POR_PAGINA, listadoCuadrilla.getSize());
        paginacion.put(Constantes.TOTAL_ITEMS, listadoCuadrilla.getTotalElements());
        paginacion.put("total_paginas", listadoCuadrilla.getTotalPages());
        paginacion.put(Constantes.TIENE_PAGINA_SIGUIENTE, listadoCuadrilla.hasNext());
        paginacion.put(Constantes.TIENE_PAGINA_ANTERIOR, listadoCuadrilla.hasPrevious());

        respuesta.put(Constantes.PAGINACION, paginacion);

        return ResponseEntity.ok(respuesta);
    }

    @PostMapping("/monitoreo/listarPaginado")
    @Operation(summary = "Obtiene el listado de cuadrillas por EPS para monitoreo")
    @ApiResponse(responseCode = "200", description = "Listado de cuadrillas obtenido correctamente")
    public ResponseEntity<?> obtenerListadoCuadrillaPaginadoParaMonitoreo(@RequestBody MantenimientoCuadrillaFiltroRequestDTO request) {
        Page<ListarMantenimientoCuadrillaDTO> listadoCuadrilla = service.listarParaMantenimientoPorFiltrosPaginado(request);
        
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("datos", listadoCuadrilla.getContent()); 
        
        Map<String, Object> paginacion = new HashMap<>();
        paginacion.put(Constantes.PAGINA_ACTUAL, listadoCuadrilla.getNumber());
        paginacion.put(Constantes.POR_PAGINA, listadoCuadrilla.getSize());
        paginacion.put(Constantes.TOTAL_ITEMS, listadoCuadrilla.getTotalElements());
        paginacion.put("total_paginas", listadoCuadrilla.getTotalPages());
        paginacion.put(Constantes.TIENE_PAGINA_SIGUIENTE, listadoCuadrilla.hasNext());
        paginacion.put(Constantes.TIENE_PAGINA_ANTERIOR, listadoCuadrilla.hasPrevious());

        respuesta.put(Constantes.PAGINACION, paginacion);

        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/calendario/{epsId}")
    @Operation(summary = "Obtiene el calendario de cuadrillas por EPS")
    public ResponseEntity<?> obtenerCalendarioCuadrilla(@PathVariable Integer epsId) {
        List<ListaCalendarioCuadrillaDTO> calendarioCuadrilla = service.obtenerListaCalendarioCuadrilla(epsId);
        return ResponseEntity.ok(calendarioCuadrilla);
    }

}
