package org.core.otass.infrastructure.controller;

import org.core.otass.application.dto.eventos.EventoToListRequestDTO;
import org.core.otass.application.service.EventoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/evento")
@Tag(name = "Evento", description = "Operaciones relacionadas con eventos de las alarmas")
public class EventoController {

    private final EventoService eventoService;

    @PostMapping("/listar")
    @Operation(summary = "Listar datos de alarmas")
    public ResponseEntity<?> listarEventos(@RequestBody EventoToListRequestDTO request) {
        return eventoService.listarEventos(request);
    }
    
    @GetMapping("/obtener-eventos-movil")
    @Operation(summary = "Listar eventos movil", description = "Lista los eventos del app movil")
    @ApiResponse(responseCode = "200", description = "Eventos recuperados exitosamente")
    public ResponseEntity<?> obtenerEventosMaestro(
        @RequestParam String identificador,
        @RequestParam(required = false) String codigo
    ) {
        return ResponseEntity.ok(eventoService.obtenerEventosMovil(identificador, codigo));
    }
}