package org.core.otass.infrastructure.controller;

import org.core.otass.application.dto.PerfilPorUsuarioRequestDTO;
import org.core.otass.application.service.PerfilPorUsuarioService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@RestController
@RequestMapping("/api/perfilPorUsuario")
@RequiredArgsConstructor

@Tag(name = "PerfilPorUsuario", description = "Operaciones realizadas con el perfil por usuario")
public class PerfilPorUsuarioController {
    
    private final PerfilPorUsuarioService service;

    @GetMapping("obtenerPerfilPorUsuario")
    @Operation(summary = "Obtener lista de perfiles por usuario", description = "Endpoint para obtener la lista de perfiles asociados a un usuario en un sistema")
    @ApiResponse(responseCode = "200", description = "Listado de perfiles obtenido correctamente")
    public ResponseEntity<?> obtenerPerfilPorUsuario(@RequestParam Integer usuarioId, @RequestParam Integer sistemaId, @RequestParam Integer epsId) {
        return ResponseEntity.ok(service.obtenerPerfilesPorUsuario(usuarioId, sistemaId, epsId));
    }

    @PostMapping("asociarPerfilPorUsuario")
    @Operation(summary = "Asociar perfil a usuario", description = "Endpoint para asociar un perfil a un usuario en un sistema")
    @ApiResponse(responseCode = "200", description = "Perfil asociado correctamente")
    public ResponseEntity<?> asociarPerfilPorUsuario(@RequestBody PerfilPorUsuarioRequestDTO request) {
        return ResponseEntity.ok(service.asociarPerfilPorUsuario(request));
    }   
}
