package org.core.otass.infrastructure.controller;

import java.util.HashMap;
import java.util.Map;

import org.core.otass.application.dto.AuditoriaDatosRequest;
import org.core.otass.application.dto.AuditoriaRequestDTO;
import org.core.otass.application.dto.MessageDTO;
import org.core.otass.application.dto.ListaAuditoriaDTO;
import org.core.otass.application.service.LogAuditoriaAccionesService;
import org.core.otass.application.util.Constantes;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Page;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/log-auditoria-acciones")
@Tag(name = "Log Auditoría Acciones", description = "Operaciones relacionadas a los logs de auditoría de acciones")  
public class LogAuditoriaAccionesController {
    private final LogAuditoriaAccionesService auditoriaService;

    // Aquí puedes agregar los endpoints necesarios para interactuar con el servicio de auditoría
    @PostMapping("/listar")
    public ResponseEntity<?> obtenerListaAuditoriaAcciones(@RequestBody AuditoriaRequestDTO request) {
        return ResponseEntity.ok(auditoriaService.obtenerListaAuditoriaAcciones(
                request.getEpsId(),
                request.getAccionId(),
                request.getModuloId(),
                request.getFechaInicio(),
                request.getFechaFin(),
                request.getUsuarioId()
        ));
    } 

    @PostMapping("/listarPaginado")
    @Operation(summary = "Obtiene una lista de auditoría de acciones paginada",
               description = "Este endpoint permite obtener una lista de auditoría de acciones con paginación, filtrando por EPS, acción, módulo, fechas y usuario.")
    public ResponseEntity<?> obtenerListaAuditoriapaginado(@Valid @RequestBody AuditoriaRequestDTO request) {
        Page<ListaAuditoriaDTO> pagina = auditoriaService.obtenerListaAuditoriaPaginado(
                request.getEpsId(),
                request.getAccionId(),
                request.getModuloId(),
                request.getFechaInicio(),
                request.getFechaFin(),
                request.getUsuarioId(),
                request.getPagina(),
                request.getTamanioPagina()
        );

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("datos", pagina.getContent()); 

        Map<String, Object> paginacion = new HashMap<>();
        paginacion.put(Constantes.PAGINA_ACTUAL, pagina.getNumber());
        paginacion.put(Constantes.POR_PAGINA, pagina.getSize());
        paginacion.put(Constantes.TOTAL_ITEMS, pagina.getTotalElements());
        paginacion.put("total_paginas", pagina.getTotalPages());
        paginacion.put(Constantes.TIENE_PAGINA_SIGUIENTE, pagina.hasNext());
        paginacion.put(Constantes.TIENE_PAGINA_ANTERIOR, pagina.hasPrevious());

        respuesta.put(Constantes.PAGINACION, paginacion);

        return ResponseEntity.ok(respuesta);
    }

    @PostMapping("/registrar")
    @Operation(summary = "Registra una acción de auditoría",
               description = "Este endpoint permite registrar una acción de auditoría con los detalles proporcionados.")
    public ResponseEntity<?> registrarAuditoria(@RequestBody AuditoriaDatosRequest request) {
        auditoriaService.registrarAuditoriaConTipoMaestro(
            request.getModuloCodigo(),
            request.getAccionCodigo(),
            request.getActividad(),
            request.getObservacion(),
            request.getValorAnterior(),
            request.getValorNuevo()
        );

        return ResponseEntity.ok(new MessageDTO("Auditoría registrada correctamente."));
    }

    @GetMapping("/{idAuditoria}")
    @Operation(summary = "Obtiene los detalles de una auditoría por ID",
               description = "Este endpoint permite obtener los detalles de una auditoría específica utilizando su ID.")
    public ResponseEntity<?> obtenerListaAuditoriaAcciones(@PathVariable Integer idAuditoria) {
        if (idAuditoria == null) {
            return ResponseEntity.badRequest().body("El idAuditoria no puede ser nulo");
        }
        return ResponseEntity.ok(auditoriaService.obtenerListaAuditoriaAcciones(idAuditoria));
    }

}
