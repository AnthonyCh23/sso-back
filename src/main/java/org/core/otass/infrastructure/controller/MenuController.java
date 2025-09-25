package org.core.otass.infrastructure.controller;

import org.core.otass.application.dto.MenuRegistroDTO;
import org.core.otass.application.service.MenuService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/menu")
@Tag(name = "Menu", description = "API para gestionar los registros de Menu")
public class MenuController {
    private final MenuService menuService;

    @GetMapping("/obtenerListaMenus")
    @Operation(summary = "Obtiene los menus por empresa y sistema")
    public ResponseEntity<?> obtenerMenusPorEmpresaYSistema(
        @RequestParam Integer epsId, 
        @RequestParam String grupo, 
        @RequestParam Integer orden,
        @RequestParam String nombre, 
        @RequestParam Integer sistemaId,
        @RequestParam Integer paginaActual,
        @RequestParam Integer itemsPorPagina
    ) {
        return ResponseEntity.ok(menuService.obtenerMenusPorEmpresaYSistema(epsId, grupo, orden, nombre, sistemaId, paginaActual, itemsPorPagina));
    }

    @GetMapping("/grupos")
    @Operation(summary = "Obtiene los grupos de los menus por empresa y sistema")
    public ResponseEntity<?> obtenerGruposPorEmpresaYSistema(@RequestParam Integer epsId,
            @RequestParam Integer sistemaId) {
        return ResponseEntity.ok(menuService.obtenerGruposPorEmpresaYSistema(epsId, sistemaId));
    }

    @PostMapping("/registrar")
    @Operation(summary = "Registro de menu", description = "Este endpoint es para registrar nuevos menus")
    public ResponseEntity<?> registrarMenu(@RequestBody MenuRegistroDTO request) {
        return ResponseEntity.ok(menuService.registrarMenu(request));
    }

    @PostMapping("/editar")
    @Operation(summary = "Edición de menú", description = "Este endpoint es para editar un menú existente")
    public ResponseEntity<?> editarMenu(@RequestBody MenuRegistroDTO request) {
        return ResponseEntity.ok(menuService.editarMenu(request));
    }

    @PostMapping("/eliminar")
    @Operation(summary = "Eliminación de menú", description = "Este endpoint es para eliminar un menú existente")
    public ResponseEntity<?> eliminarMenu(@RequestBody MenuRegistroDTO request) {
        return ResponseEntity.ok(menuService.eliminarEnCascada(request));
    }
    @GetMapping("/jerarquia")
    @Operation(summary = "Obtiene los menus por empresa y sistema en jerarquía")
    public ResponseEntity<?> obtenerMenuJerarquia(@RequestParam Integer epsId, @RequestParam Integer sistemaId,@RequestParam Integer usuarioId) {
        return ResponseEntity.ok(menuService.obtenerListadoMenuJerarquico(epsId, sistemaId,usuarioId));
    }

    @PostMapping("/verificar-nombre")
    @Operation(summary = "Verificacion de menú ya existente", description = "Este endpoint es verificar el nombre del menú")
    @ApiResponse(responseCode = "200", description = "Se verifico rol correctamente")
    public ResponseEntity<?> menuExiste(@RequestBody MenuRegistroDTO request) {
        return ResponseEntity.ok(menuService.yaExistemaMenuConNombre(request));
    }


}
