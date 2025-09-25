package org.core.otass.infrastructure.controller;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.core.otass.application.dto.materiales.MovimientoAlmacenRequestDTO;
import org.core.otass.application.dto.movimientos.KardexResponseDTO;
import org.core.otass.application.dto.movimientos.MovimientoAlmacenResponseDTO;
import org.core.otass.application.service.MovimientoAlmacenService;
import org.core.otass.application.util.Constantes;
import org.springframework.data.domain.Page;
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
@RequestMapping("/api/movimientos")
@RequiredArgsConstructor
@Tag(name = "Movimientos de Almacén", description = "Operaciones relacionadas a movimientos de almacén")
public class MovimientoAlmacenController {

    private final MovimientoAlmacenService movimientoAlmacenService;

    @PostMapping
    @Operation(summary = "Registrar un nuevo movimiento de almacén")
    public ResponseEntity<MovimientoAlmacenResponseDTO> registrar(@RequestBody MovimientoAlmacenRequestDTO dto) {
        MovimientoAlmacenResponseDTO movimiento = movimientoAlmacenService.registrarMovimiento(dto);
        return ResponseEntity.ok(movimiento);
    }

    @GetMapping("/stock")
    @Operation(summary = "Obtener stock actual de un material en un almacén")
    public ResponseEntity<Integer> obtenerStockActual(
            @RequestParam Integer epsId,
            @RequestParam String codigoMaterial,
            @RequestParam Integer almacenId) {
        Integer stock = movimientoAlmacenService.obtenerStockActual(epsId, codigoMaterial, almacenId);
        return ResponseEntity.ok(stock);
    }

    @GetMapping
    @Operation(summary = "Listar movimientos de almacén por EPS")
    public ResponseEntity<Map<String, Object>> listarPorEps(
            @RequestParam Integer epsId,
            @RequestParam(required = false) String numeroMovAlm,
            @RequestParam(required = false) String codigoTipoMovimiento,
            @RequestParam(required = false) Integer almacenId,
            @RequestParam(required = false) Integer pagina,
            @RequestParam(required = false) Integer tamanioPagina) {
        Page<MovimientoAlmacenResponseDTO> movimientos = movimientoAlmacenService.listarPorEps(epsId, numeroMovAlm, codigoTipoMovimiento, almacenId, pagina, tamanioPagina);
        Map<String, Object> response = new HashMap<>();
        response.put("datos", movimientos.getContent());

        Map<String, Object> paginacion = new HashMap<>();
        paginacion.put(Constantes.PAGINA_ACTUAL, movimientos.getNumber() + 1);
        paginacion.put(Constantes.POR_PAGINA, movimientos.getSize());
        paginacion.put(Constantes.TOTAL_ITEMS, movimientos.getTotalElements());
        paginacion.put("total_paginas", movimientos.getTotalPages());
        paginacion.put(Constantes.TIENE_PAGINA_SIGUIENTE, movimientos.hasNext());
        paginacion.put(Constantes.TIENE_PAGINA_ANTERIOR, movimientos.hasPrevious());

        response.put(Constantes.PAGINACION, paginacion);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/kardex")
    @Operation(summary = "Listar Kardex de materiales")
    public ResponseEntity<KardexResponseDTO> listarKardex(
            @RequestParam Integer almacenId,
            @RequestParam String codigoMaterial,
            @RequestParam(required = false) LocalDate fechaInicio,
            @RequestParam(required = false) LocalDate fechaFin) {
        return ResponseEntity.ok(movimientoAlmacenService.obtenerKardex(almacenId, codigoMaterial, fechaInicio, fechaFin));
    }

}
