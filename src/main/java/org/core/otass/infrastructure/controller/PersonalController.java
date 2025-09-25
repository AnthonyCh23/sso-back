package org.core.otass.infrastructure.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.core.otass.application.dto.PersonalDetalleDTO;
import org.core.otass.application.dto.PersonalFiltroDTO;
import org.core.otass.application.dto.PersonalFiltroRequestDTO;
import org.core.otass.application.service.PersonalService;
import org.core.otass.application.util.Constantes;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/personal")
@RequiredArgsConstructor
@Tag(name = "Personal", description = "Operaciones relacionadas a personal")
public class PersonalController {

    private final PersonalService personalService;

    @PostMapping("/")
    @Operation(summary = "Listar personal por EPS ID")
    @ApiResponse(responseCode = "200", description = "Lista de persoanl filtrados por EPS ID")
    public ResponseEntity<?> listarResponsables(@RequestBody PersonalFiltroRequestDTO request) {
        return ResponseEntity.ok(personalService.listarResponsablesPorEps(request));
    }

    @PostMapping("/filtrar")
    @Operation(summary = "Listar personal por filtro")
    public ResponseEntity<List<PersonalDetalleDTO>> filtrarPersonal(@RequestBody PersonalFiltroDTO filtro) {
        return ResponseEntity.ok(personalService.filtrarPersonal(filtro));
    }

    @PostMapping("/filtrar-paginado")
    @Operation(summary = "Listar personal por filtro con paginación")
    public ResponseEntity<?> filtrarPersonalPaginado(
            @RequestBody PersonalFiltroDTO filtro,
            @RequestParam(defaultValue = "1") int pagina,
            @RequestParam(defaultValue = "10") int tamanioPagina) {

        Page<PersonalDetalleDTO> paginaPersonal = personalService.filtrarPersonalPaginado(filtro, pagina, tamanioPagina);

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("datos", paginaPersonal.getContent());

        Map<String, Object> paginacion = new HashMap<>();
        paginacion.put(Constantes.PAGINA_ACTUAL, paginaPersonal.getNumber() + 1);
        paginacion.put(Constantes.POR_PAGINA, paginaPersonal.getSize());
        paginacion.put(Constantes.TOTAL_ITEMS, paginaPersonal.getTotalElements());
        paginacion.put("total_paginas", paginaPersonal.getTotalPages());
        paginacion.put(Constantes.TIENE_PAGINA_SIGUIENTE, paginaPersonal.hasNext());
        paginacion.put(Constantes.TIENE_PAGINA_ANTERIOR, paginaPersonal.hasPrevious());

        respuesta.put(Constantes.PAGINACION, paginacion);

        return ResponseEntity.ok(respuesta);
    }

    @PostMapping("/crear")
    @Operation(summary = "Crear nuevo personal")
    @ApiResponse(responseCode = "201", description = "Personal creado exitosamente")
    public ResponseEntity<PersonalDetalleDTO> crearPersonal(@RequestBody PersonalDetalleDTO dto) {
        return ResponseEntity.status(201).body(personalService.crearPersonal(dto));
    }

    @PutMapping("/editar/{id}")
    @Operation(summary = "Editar personal existente")
    @PatchMapping("/editar/{id}")
    public ResponseEntity<PersonalDetalleDTO> modificarPersonal(
            @PathVariable Integer id,
            @RequestBody PersonalDetalleDTO dto) {
        PersonalDetalleDTO actualizado = personalService.modificarPersonal(id, dto);
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/eliminar/{id}")
    @Operation(summary = "Eliminar lógicamente personal")
    public ResponseEntity<Map<String, String>> eliminarPersonal(@PathVariable Integer id) {
        personalService.eliminarLogico(id);
        Map<String, String> response = new HashMap<>();
        response.put(Constantes.MENSAJE_LABEL, "Usuario eliminado lógicamente");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/descargarPlantilla")
    @Operation(summary = "Descargar plantilla de carga de archivos", description = "Este endpoint descarga el archivo para la carga de personal")
    public ResponseEntity<?> descargarImagen(@RequestParam String fileName) {
        try {
            return ResponseEntity.ok(personalService.descargarPlantilla(fileName));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/disponibles")
    @Operation(summary = "Listar personal disponible por EPS ID")
    @ApiResponse(responseCode = "200", description = "Lista de personal disponible filtrados por EPS ID")
    public ResponseEntity<?> listarResponsablesDisponibles(@RequestBody PersonalFiltroRequestDTO request) {
        return ResponseEntity.ok(personalService.listarResponsablesDisponiblesPorEps(request));
    }

    @PostMapping("/disponibles/edicion")
    @Operation(summary = "Listar personal disponible por EPS ID")
    @ApiResponse(responseCode = "200", description = "Lista de personal disponible filtrados por EPS ID")
    public ResponseEntity<?> listarResponsablesDisponiblesEdicion(@RequestBody PersonalFiltroRequestDTO request) {
        return ResponseEntity.ok(personalService.listarResponsablesDisponiblesEdicionPorEps(request));
    }

    @PostMapping("/buscarPorCorreo")
    @Operation(summary = "Buscar personal por correo y EPS ID")
    public ResponseEntity<?> buscarPorCorreo(@RequestBody PersonalFiltroRequestDTO request) {
        return ResponseEntity.ok(personalService.obtenerResponsablePorEpsYCorreo(request));
    }

    @PostMapping("/buscar/almacen")
    @Operation(summary = "Buscar personal por cargo y EPS ID")
    public ResponseEntity<?> buscarPorCargo(@RequestBody PersonalFiltroRequestDTO request) {
        return ResponseEntity.ok(personalService.obtenerPersonalPorCargo(request));
    }
}
