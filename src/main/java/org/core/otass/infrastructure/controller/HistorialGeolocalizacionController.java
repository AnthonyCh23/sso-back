package org.core.otass.infrastructure.controller;

import org.core.otass.application.dto.GeoreferenciacionListadoDTO;
import org.core.otass.application.dto.HistorialGeolocalizacionDetalleDTO;
import org.core.otass.application.dto.RegistrarGeolocalizacionDTO;
import org.core.otass.application.service.HistorialGeolocalizacionService;
import org.core.otass.application.util.Constantes;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/geolocalizacion")
@Tag(name = "Geolocalización", description = "API para gestionar el historial de geolocalización")
public class HistorialGeolocalizacionController {

    private final HistorialGeolocalizacionService service;

    // Endpoint para filtrar registros
    @GetMapping("/filtrar")
    @Operation(
        summary = "Filtrar registros",
        description = "Devuelve registros del historial de geolocalización filtrados por número de orden, tipo de orden, estado y EPS."
    )
    public ResponseEntity<?> filtrar(
            @RequestParam(required = false) String nroOrden,
            @RequestParam(required = false) Integer tipoOrden,
            @RequestParam(required = false) Integer estado,
            @RequestParam(required = false) Integer nEpsId // <-- Nuevo parámetro
    ) {
        List<GeoreferenciacionListadoDTO> resultados = service.filtrarGeolocalizaciones(nroOrden, tipoOrden, estado, nEpsId);
        return ResponseEntity.ok(resultados);
    }

    @GetMapping("/filtrar-paginado")
    @Operation(
        summary = "Filtrar registros paginados",
        description = "Devuelve registros del historial de geolocalización filtrados y paginados por número de orden, tipo de orden, estado y EPS."
    )
    public ResponseEntity<?> filtrarPaginado(
            @RequestParam(required = false) String nroOrden,
            @RequestParam(required = false) Integer tipoOrden,
            @RequestParam(required = false) Integer estado,
            @RequestParam(required = false) Integer nEpsId,
            @RequestParam(defaultValue = "1") int pagina,
            @RequestParam(defaultValue = "10") int tamanioPagina
    ) {
        Page<GeoreferenciacionListadoDTO> paginaResultados = service.filtrarGeolocalizacionesPaginado(
                nroOrden, tipoOrden, estado, nEpsId, pagina, tamanioPagina);

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("datos", paginaResultados.getContent());

        Map<String, Object> paginacion = new HashMap<>();
        paginacion.put(Constantes.PAGINA_ACTUAL, paginaResultados.getNumber() + 1);
        paginacion.put(Constantes.POR_PAGINA, paginaResultados.getSize());
        paginacion.put(Constantes.TOTAL_ITEMS, paginaResultados.getTotalElements());
        paginacion.put("total_paginas", paginaResultados.getTotalPages());
        paginacion.put(Constantes.TIENE_PAGINA_SIGUIENTE, paginaResultados.hasNext());
        paginacion.put(Constantes.TIENE_PAGINA_ANTERIOR, paginaResultados.hasPrevious());

        respuesta.put(Constantes.PAGINACION, paginacion);

        return ResponseEntity.ok(respuesta);
    }

    // Endpoint para registrar una nueva geolocalización
    @PostMapping("/registrar")
    @Operation(
        summary = "Registrar geolocalización",
        description = "Registra un nuevo historial de geolocalización con los datos proporcionados."
    )
    public ResponseEntity<?> registrar(@RequestBody RegistrarGeolocalizacionDTO dto) {
        HistorialGeolocalizacionDetalleDTO resultado = service.registrarGeolocalizacion(dto);
        return ResponseEntity.ok(resultado);
    }

    // Endpoint para visualizar el detalle de una geolocalización
     @GetMapping("/detalle/{id}")
    @Operation(
        summary = "Visualizar detalle",
        description = "Devuelve el detalle de una geolocalización específica."
    )
    public ResponseEntity<?> visualizarDetalle(@PathVariable Integer id) {
        HistorialGeolocalizacionDetalleDTO detalle = service.visualizarDetalle(id);
        return ResponseEntity.ok(detalle);
    }

    // Endpoint para cambiar el estado de una geolocalización
    @PutMapping("/cambiar-estado/{id}")
    @Operation(
        summary = "Cambio de estado",
        description = "Actualiza el estado de una geolocalización específica."
    )
    public ResponseEntity<?> cambiarEstado(
            @PathVariable Integer id,
            @RequestParam Integer nuevoEstado,
            @RequestParam String comentario,
            @RequestParam Integer usuarioModificacion) {
        HistorialGeolocalizacionDetalleDTO resultado = service.cambioDeEstado(id, nuevoEstado, comentario, usuarioModificacion);
        return ResponseEntity.ok(resultado);
    }
}