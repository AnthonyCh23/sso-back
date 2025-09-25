package org.core.otass.infrastructure.controller;

import java.util.List;

import org.core.otass.application.dto.EpsIdRequestDTO;
import org.core.otass.application.dto.dispositivo.DispositivoMovilEditarRequestDTO;
import org.core.otass.application.dto.dispositivo.DispositivoMovilRequestDTO;
import org.core.otass.application.dto.dispositivo.DispositivoMovilResponseDTO;
import org.core.otass.application.service.DispositivoMovilService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/dispositivos")
@RequiredArgsConstructor
@Tag(name = "Dispositivo Móvil", description = "Operaciones relacionadas a dispositivos móviles")
public class DispositivoMovilController {

    private final DispositivoMovilService service;

    @PostMapping
    @Operation(summary = "Registrar un nuevo dispositivo móvil")
    public ResponseEntity<DispositivoMovilResponseDTO> registrarDispositivo(@RequestBody DispositivoMovilRequestDTO request) {
        return ResponseEntity.ok(service.registrar(request));
    }

    @PostMapping("/listar")
    @Operation(summary = "Listar todos los dispositivos móviles")
    public ResponseEntity<List<DispositivoMovilResponseDTO>> listarDispositivos(@RequestBody EpsIdRequestDTO requestDTO) {
        return ResponseEntity.ok(service.listar(requestDTO.getEpsId()));
    }

    @PutMapping("/editar")
    @Operation(summary = "Editar un dispositivo móvil")
    public ResponseEntity<DispositivoMovilResponseDTO> editarDispositivo(@RequestBody DispositivoMovilEditarRequestDTO request) {
        return ResponseEntity.ok(service.editar(request));
    }

    @DeleteMapping("/eliminar/{id}")
    @Operation(summary = "Eliminar (soft delete) un dispositivo móvil")
    public ResponseEntity<Void> eliminarDispositivo(@PathVariable Integer id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

}
