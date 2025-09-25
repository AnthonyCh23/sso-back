package org.core.otass.infrastructure.controller;

import java.util.List;

import org.core.otass.application.dto.OrdenTipoListaDTO;
import org.core.otass.application.service.OrdenTipoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ordenes-tipos")
@Tag(name = "Tipos de Ordenes", description = "Operaciones relacionadas a tipos de ordenes")
public class OrdenTipoController {
    
    private final OrdenTipoService ordenTipoService;

    @GetMapping
    @Operation(summary = "Listar tipos de ordenes")
    public ResponseEntity<?> listar() {
        List<OrdenTipoListaDTO> ordenesTipos = ordenTipoService.listarOrdenTipo();
        return ResponseEntity.ok(ordenesTipos);
    }

}
