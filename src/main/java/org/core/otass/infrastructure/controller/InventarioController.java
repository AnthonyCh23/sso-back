package org.core.otass.infrastructure.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.core.otass.application.dto.inventario.InventarioDTO;
import org.core.otass.application.dto.inventario.MaterialStockDTO;
import org.core.otass.application.dto.inventario.MaterialesDto;
import org.core.otass.application.service.InventarioService;
import org.core.otass.application.util.Constantes;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/inventario")
@RequiredArgsConstructor
@Tag(name = "Inventario", description = "Operaciones relacionadas con el inventario")
public class InventarioController {

    private final InventarioService inventarioService;

    @GetMapping
    @Operation(summary = "Listar inventario por EPS y Almacén")
    public ResponseEntity<Map<String, Object>> listarInventario(
            @RequestParam Integer epsId,
            @RequestParam Integer almacenId,
            @RequestParam(required = false) Integer pagina,
            @RequestParam(required = false) Integer tamanioPagina) {
        Page<InventarioDTO> inventario = inventarioService.obtenerInventario(epsId, almacenId, pagina, tamanioPagina);
        Map<String, Object> response = new HashMap<>();
        response.put("datos", inventario.getContent());

        Map<String, Object> paginacion = new HashMap<>();
        paginacion.put(Constantes.PAGINA_ACTUAL, inventario.getNumber() + 1);
        paginacion.put(Constantes.POR_PAGINA, inventario.getSize());
        paginacion.put(Constantes.TOTAL_ITEMS, inventario.getTotalElements());
        paginacion.put("total_paginas", inventario.getTotalPages());
        paginacion.put(Constantes.TIENE_PAGINA_SIGUIENTE, inventario.hasNext());
        paginacion.put(Constantes.TIENE_PAGINA_ANTERIOR, inventario.hasPrevious());

        response.put(Constantes.PAGINACION, paginacion);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/materiales")
    @Operation(summary = "Listar materiales por Almacén")
    public ResponseEntity<List<MaterialesDto>> listarMaterialesPorAlmacen(
            @RequestParam Integer almacenId) {
        return ResponseEntity.ok(inventarioService.obtenerMaterialesPorAlmacen(almacenId));
    }

    @GetMapping("/materiales/stock")
    @Operation(summary = "Listar stock por código de material")
    public ResponseEntity<List<MaterialStockDTO>> listarStockPorCodigoMaterial(
            @RequestParam String codigoMaterial) {
        return ResponseEntity.ok(inventarioService.obtenerStockPorCodigoMaterial(codigoMaterial));
    }

}
