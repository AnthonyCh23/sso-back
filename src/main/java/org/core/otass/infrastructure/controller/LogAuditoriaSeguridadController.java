package org.core.otass.infrastructure.controller;

import org.core.otass.application.dto.InsertLogAuditoriaSeguridadDTO;
import org.core.otass.application.dto.LogAuditoriaSeguridadRequestDTO;
import org.core.otass.application.service.LogAuditoriaSeguridadService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/log-auditoria-seguridad")
@RequiredArgsConstructor
@Tag(name = "Log Auditoria Seguridad", description = "Operaciones relacionadas con el log de auditoría de seguridad")
public class LogAuditoriaSeguridadController {

    private final LogAuditoriaSeguridadService logAuditoriaSeguridadService;

    @PostMapping("/obtenerLogAuditoriaSeguridad")
    public ResponseEntity<?> obtenerListaAuditoriaSeguridad(@RequestBody LogAuditoriaSeguridadRequestDTO request) {
        return ResponseEntity.ok(logAuditoriaSeguridadService.obtenerListaAuditoriaSeguridad(
            request.getEpsId(),
            request.getModulo(),
            request.getAccion(),
            request.getFechaInicio(),
            request.getFechaFin(),
            request.getUsuario(),
            request.getPaginaActual(),
            request.getItemsPorPagina()
        ));
    }

    @PostMapping("/registrarAuditoriaSeguridad")
    public void registrarAuditoriaSeguridad(@RequestBody InsertLogAuditoriaSeguridadDTO request) {
        logAuditoriaSeguridadService.registrarAuditoriaMaestroSeguridad(
            request.getCodigoModulo(),
            request.getCodigoAccion(),
            request.getActividad(),
            request.getObservacion(),
            request.getValorAnterior(),
            request.getValorNuevo()
        );
    }
}