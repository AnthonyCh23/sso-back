package org.core.otass.infrastructure.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.core.otass.application.dto.RolPorUsuarioRequestDTO;
import org.core.otass.application.service.RolPorUsuarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/rolPorUsuario")
@RequiredArgsConstructor

@Tag(name = "RolPorUsuario", description = "Operaciones realizadas con el rol por usuario")
public class RolPorUsuarioController {

    private final RolPorUsuarioService service;

    @GetMapping("/obtenerRolesPorUsuario")
    public ResponseEntity<?> obtenerRolesPorUsuario(@RequestParam Integer usuarioId, @RequestParam Integer sistemaId, @RequestParam Integer epsId) {
        return ResponseEntity.ok(service.obtenerRolesPorUsuario(usuarioId, sistemaId, epsId));
    }

    @PostMapping("/asociarRolPorUsuario")
    public ResponseEntity<?> asociarRolPorUsuario(@RequestBody List<RolPorUsuarioRequestDTO> requestList) {
        return ResponseEntity.ok(service.asociarRolPorUsuario(requestList));
    }

    @PostMapping("/actualizar-rol-activo")
    public ResponseEntity<?> actualizarRolActivoUsuario(@RequestBody List<RolPorUsuarioRequestDTO> requestList) {
        return ResponseEntity.ok(service.actualizarRolActivoUsuario(requestList));
    }
    @GetMapping("/obtener-roles-usuarios-asociados")
    public ResponseEntity<?> obtenerRolesPorUsuarioAsociados(@RequestParam Integer usuarioId, @RequestParam Integer sistemaId) {
        return ResponseEntity.ok(service.obtenerRolesPorUsuarioAsociados(usuarioId, sistemaId));
    }
}
