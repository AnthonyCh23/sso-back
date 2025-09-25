package org.core.otass.infrastructure.controller;

import org.core.otass.application.dto.ClienteResponseDTO;
import org.core.otass.application.dto.InfoClienteRequestDTO;
import org.core.otass.application.service.InfoClienteAlnService;
import org.core.otass.application.service.InfoClienteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/cliente")
@RequiredArgsConstructor
@Tag(name = "InfoCliente", description = "Controlador para obtener información del cliente")
public class InfoClienteController {

    private final InfoClienteService infoClienteService;
    private final InfoClienteAlnService consultaClienteService;

    @PostMapping("/info")
    @Operation(summary = "Obtener información del cliente", description = "Obtiene la información del cliente a partir del número de conexión")
    public ResponseEntity<ClienteResponseDTO> obtenerInfoCliente(@RequestBody InfoClienteRequestDTO request) {
        return ResponseEntity.ok(infoClienteService.obtenerInfoCliente(request.getEpsId(), request.getNumeroConexion()));
    }

    @PostMapping("/aln/info")
    public ResponseEntity<ClienteResponseDTO> obtenerCliente(@RequestBody InfoClienteRequestDTO request) {
        return ResponseEntity.ok(consultaClienteService.obtenerDatosPorCodigo(request.getEpsId(), request.getNumeroConexion()));
    }
    
}
