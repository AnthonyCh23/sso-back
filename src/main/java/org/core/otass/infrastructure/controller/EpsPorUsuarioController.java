package org.core.otass.infrastructure.controller;


import org.core.otass.application.dto.ListarEpsPorUsuarioRequestDTO;
import org.core.otass.application.service.EpsPorUsuarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/EmpresaporUsuario")
@RequiredArgsConstructor
@Tag(name = "EmpresaporUsuario", description = "Operaciones realizadas con el eps del usuario")
public class EpsPorUsuarioController {
        private final EpsPorUsuarioService service;

        @PostMapping("/listar")
        @Operation(summary = "Obtiene eps por usuario")
        public ResponseEntity<?> listar(@Valid @RequestBody ListarEpsPorUsuarioRequestDTO request) {
            return ResponseEntity.ok(service.listarEpsPorUsuario(request.getUsuarioId()));
        }
}
