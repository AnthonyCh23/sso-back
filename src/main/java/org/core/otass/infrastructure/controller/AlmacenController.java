package org.core.otass.infrastructure.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.core.otass.application.dto.MessageDTO;
import org.core.otass.application.dto.almacen.AlmacenDTO;
import org.core.otass.application.dto.almacen.AlmacenRequestDTO;
import org.core.otass.application.dto.almacen.AlmacenResponseDTO;
import org.core.otass.application.dto.almacen.AlmacenSelectorDTO;
import org.core.otass.application.service.AlmacenService;
import org.core.otass.application.util.Constantes;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/almacenes")
@RequiredArgsConstructor
@Tag(name = "Almacenes", description = "Operaciones relacionadas con almacenes")
public class AlmacenController {

    private final AlmacenService service;

    @PostMapping
    @Operation(summary = "Registrar un nuevo almacén", description = "Registra un nuevo almacén en el sistema.")
    public ResponseEntity<AlmacenResponseDTO> registrarAlmacen(@RequestBody AlmacenRequestDTO request) {
        return ResponseEntity.ok(service.registrarAlmacen(request));
    }

    @GetMapping("/eps")
    @Operation(summary = "Listar almacenes paginados por EPS", description = "Lista todos los almacenes paginados asociados a una EPS específica.")
    public ResponseEntity<Map<String, Object>> listarPorEps(@RequestParam Integer epsId,
            @RequestParam(defaultValue = "1") Integer pagina,
            @RequestParam(defaultValue = "10") Integer tamanioPagina) {
        Page<AlmacenDTO> page = service.listarPorEps(epsId, pagina, tamanioPagina);
        Map<String, Object> response = new HashMap<>();
        response.put("datos", page.getContent());

        Map<String, Object> paginacion = new HashMap<>();
        paginacion.put(Constantes.PAGINA_ACTUAL, page.getNumber() + 1);
        paginacion.put(Constantes.POR_PAGINA, page.getSize());
        paginacion.put(Constantes.TOTAL_ITEMS, page.getTotalElements());
        paginacion.put("total_paginas", page.getTotalPages());
        paginacion.put(Constantes.TIENE_PAGINA_SIGUIENTE, page.hasNext());
        paginacion.put(Constantes.TIENE_PAGINA_ANTERIOR, page.hasPrevious());

        response.put(Constantes.PAGINACION, paginacion);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/eps/{epsId}")
    @Operation(summary = "Listar todos los almacenes", description = "Lista todos los almacenes disponibles en el sistema.")
    public ResponseEntity<List<AlmacenSelectorDTO>> listarTodos(@PathVariable Integer epsId) {
        return ResponseEntity.ok(service.listarTodos(epsId));
    }

    @PutMapping("/")
    @Operation(summary = "Editar almacén", description = "Edita los datos de un almacén existente.")
    public ResponseEntity<AlmacenResponseDTO> editarAlmacen(
            @RequestBody AlmacenRequestDTO request) {
        return ResponseEntity.ok(service.editarAlmacen(request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar almacén", description = "Realiza una eliminación lógica del almacén.")
    public ResponseEntity<MessageDTO> eliminarAlmacen(@PathVariable Integer id) {
        service.eliminarAlmacen(id);
        return ResponseEntity.ok(new MessageDTO("Almacén eliminado con éxito."));
    }

}
