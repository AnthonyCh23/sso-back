package org.core.otass.infrastructure.controller;

import org.core.otass.application.dto.ListarRolRequestDTO;
import org.core.otass.application.dto.RolRegistroDTO;
import org.core.otass.application.service.RolService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/rol")
@RequiredArgsConstructor
@Tag(name = "Rol", description = "Operaciones realizadas con el rol")
public class RolController {
    private final RolService service;

    @PostMapping("/listar-por-usuario")
    @Operation(summary = "Obtiene roles del usuario activo")
    @ApiResponse(responseCode = "200", description = "Se obtuvieron los roles correctamente")
    public ResponseEntity<?> listarRolporUsuario(@Valid @RequestBody ListarRolRequestDTO request) {
        return ResponseEntity.ok(service.obtenerRolUsuario(request.getId()));
    }

    @PostMapping("/listar-rol")
    @Operation(summary = "Obtiene roles por empresa")
    public ResponseEntity<?> listarRolPorEmpresa(@Valid @RequestBody RolRegistroDTO request) {
        return ResponseEntity.ok(service.obtenerListaRolPorEmpresa(request));
    }

    @PostMapping("/registrar-rol")
    @Operation(summary = "Registro de rol", description = "Este endpoint es para registrar nuevos roles")
    @ApiResponse(responseCode = "200", description = "Se registro el nuevo rol correctamente")
    public ResponseEntity<?> registrarRol(@RequestBody RolRegistroDTO request) {
        return ResponseEntity.ok(service.registrarRol(request));
    }

    @PostMapping("/editar-rol")
    @Operation(summary = "Edicion de rol", description = "Este endpoint es para editar roles")
    @ApiResponse(responseCode = "200", description = "Se edito rol correctamente")
    public ResponseEntity<?> editarRol(@RequestBody RolRegistroDTO request) {
        return ResponseEntity.ok(service.editarRol(request));
    }

    @PostMapping("/eliminar-rol")
    @Operation(summary = "Edicion de rol", description = "Este endpoint es para editar roles")
    @ApiResponse(responseCode = "200", description = "Se edito rol correctamente")
    public ResponseEntity<?> eliminarRol(@RequestBody RolRegistroDTO request) {
        return ResponseEntity.ok(service.eliminarRol(request));
    }

    @PostMapping("/verificar-nombre")
    @Operation(summary = "Verificacion de rol ya existente", description = "Este endpoint es verificar el nombre del rol")
    @ApiResponse(responseCode = "200", description = "Se verifico rol correctamente")
    public ResponseEntity<?> rolExiste(@RequestBody RolRegistroDTO request) {
        return ResponseEntity.ok(service.yaExistePerfilConNombre(request));
    }
}
