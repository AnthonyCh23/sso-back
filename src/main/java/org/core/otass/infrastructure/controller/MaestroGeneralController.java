package org.core.otass.infrastructure.controller;

import org.core.otass.application.dto.MaestroGeneralDTO;
import org.core.otass.application.service.MaestroGeneralService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/maestro-general")
@Tag(name = "Maestro General", description = "API para gestionar los registros de Maestro General")
public class MaestroGeneralController {

    private final MaestroGeneralService service;

    @PostMapping
    @Operation(summary = "Crear un registro", description = "Crea un nuevo registro en la tabla Maestro General.")
    public ResponseEntity<?> crear(@RequestBody MaestroGeneralDTO dto) {
        return ResponseEntity.ok(service.guardar(dto));
    }

    @GetMapping
    @Operation(summary = "Obtener todos los registros", description = "Devuelve una lista de todos los registros de Maestro General.")
    public ResponseEntity<?> obtenerTodos() {
        return ResponseEntity.ok(service.obtenerTodos());
    }

    @GetMapping("/buscar")
    @Operation(
        summary = "Buscar registros",
        description = "Devuelve registros de Maestro General filtrados por nEpsId, cCodigo y opcionalmente por nItem. Si nItem no se proporciona, devuelve todos los registros que coincidan con nEpsId y cCodigo."
    )
    public ResponseEntity<?> buscar(
            @RequestParam Integer nEpsId,
            @RequestParam String cCodigo,
            @RequestParam(required = false) Integer nItem) {
        List<MaestroGeneralDTO> resultados;

        if (nItem == null) {
            // Buscar todos los registros que coincidan con nEpsId y cCodigo
            resultados = service.buscarPorEpsIdYCodigo(nEpsId, cCodigo);
        } else {
            // Buscar un registro específico por nEpsId, nItem y cCodigo
            resultados = service.buscarPorEpsItemYCodigo(nEpsId, nItem, cCodigo)
                    .map(List::of) // Convertir el resultado único en una lista
                    .orElse(List.of()); // Si no se encuentra, devolver una lista vacía
        }

        return ResponseEntity.ok(resultados);
    }

    @PutMapping
    @Operation(summary = "Actualizar un registro", description = "Actualiza un registro identificado por nEpsId, nItem y cCodigo.")
    public ResponseEntity<?> actualizar(
            @RequestParam Integer nEpsId,
            @RequestParam Integer nItem,
            @RequestParam String cCodigo,
            @RequestBody MaestroGeneralDTO dto) {
        return ResponseEntity.ok(service.actualizarCampos(nEpsId, nItem, cCodigo, dto));
    }

    @DeleteMapping
    @Operation(summary = "Eliminar un registro", description = "Marca como eliminado un registro identificado por nEpsId, nItem y cCodigo.")
    public ResponseEntity<?> eliminar(
            @RequestParam Integer nEpsId,
            @RequestParam Integer nItem,
            @RequestParam String cCodigo) {
        service.eliminarPorEpsItemYCodigo(nEpsId, nItem, cCodigo);
        return ResponseEntity.noContent().build();
    }
}