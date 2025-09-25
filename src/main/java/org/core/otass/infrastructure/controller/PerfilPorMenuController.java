package org.core.otass.infrastructure.controller;

import java.util.List;

import org.core.otass.application.dto.PerfilPorMenuRequestDTO;
import org.core.otass.application.service.PerfilPorMenuService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/perfilPorMenu")
@RequiredArgsConstructor
@Tag(name = "PerfilPorMenu", description = "Operaciones realizadas con la asociacion de menus a un perfil")
public class PerfilPorMenuController {
    
    private final PerfilPorMenuService service;
    
    @GetMapping("/obtenerMenuPorPerfil")
    @Operation(summary = "Obtener lista de menus", description = "Endpoint para obtener la lista de menus para asociacion")
    @ApiResponse(responseCode = "200", description = "Listado de menus obtenido correctamente")
    public ResponseEntity<?> obtenerMenuPorPerfil(@RequestParam Integer perfilId, @RequestParam Integer sistemaId, @RequestParam Integer epsId) {
        return ResponseEntity.ok(service.obtenerMenuPorPerfil(perfilId, sistemaId, epsId));
    }

    @PostMapping("/asociarMenuPorPerfil")
    @Operation(summary = "Asociar menus a un perfil", description = "Endpoint para asociar una lista de menus a un perfil")
    @ApiResponse(responseCode = "200", description = "Menus asociados correctamente")
    public ResponseEntity<?> asociarMenuPorPerfil(@RequestBody List<PerfilPorMenuRequestDTO> requestList) {
        return ResponseEntity.ok(service.asociarMenuPorPerfil(requestList));
    }
}