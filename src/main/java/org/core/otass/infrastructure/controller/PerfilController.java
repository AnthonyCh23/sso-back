package org.core.otass.infrastructure.controller;

import org.core.otass.application.dto.PerfilRegistroRequestDTO;
import org.core.otass.application.service.PerfilService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/perfil")
@RequiredArgsConstructor
@Tag(name = "Perfil", description = "Operaciones realizadas con el perfil")

public class PerfilController {

    private final PerfilService service;

    @PostMapping("/listarPerfiles")
    @Operation(summary = "Obtiene los perfiles activos")
    @ApiResponse(responseCode = "200", description = "Listado de perfiles obtenido correctamente")
    public ResponseEntity<?> listarPerfiles(@RequestBody PerfilRegistroRequestDTO request) {
        return ResponseEntity.ok(service.listarPerfiles(request));
    }

    @PostMapping("/registrarPerfil")
    @Operation(summary = "Registro de perfiles", description = "Este endpoint es para registrar nuevos perfiles")
    @ApiResponse(responseCode = "200", description = "Se registro el nuevo perfil correctamente")
    public ResponseEntity<?> registrarPerfil(@RequestBody PerfilRegistroRequestDTO request) {
        return ResponseEntity.ok(service.registrarPerfil(request));
    }

    @PostMapping("/editarPerfil")
    @Operation(summary = "Editar perfiles", description = "Este endpoint es para actualizar perfiles")
    @ApiResponse(responseCode = "200", description = "Perfil actualizado correctamente")
    public ResponseEntity<?> editarPerfil(@RequestBody PerfilRegistroRequestDTO request) {
        return ResponseEntity.ok(service.editarPerfil(request));
    }

    @PostMapping("/darBajaPerfil")
    @Operation(summary = "Dar de baja perfiles", description = "Este endpoint es para dar de baja a un perfil")
    @ApiResponse(responseCode = "200", description = "Perfil dado de baja")
    public ResponseEntity<?> darBajaPerfil(@RequestBody PerfilRegistroRequestDTO request) {
        return ResponseEntity.ok(service.darBajaPerfil(request));
    }

    @PostMapping("/verificar-nombre")
    @Operation(summary = "Verifica si el nombre del perfil ya existe", description = "Este endpoint es para verificar la existencia del nombre de un perfil")
    @ApiResponse(responseCode = "200", description = "Perfil consultado")
    public ResponseEntity<?> perfilExiste(@RequestBody PerfilRegistroRequestDTO request) {
        return ResponseEntity.ok(service.yaExistePerfilConNombre(request));
    }
}
