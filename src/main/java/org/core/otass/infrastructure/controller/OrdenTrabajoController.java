package org.core.otass.infrastructure.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.core.otass.application.dto.ConsultarOrdenDTO;
import org.core.otass.application.dto.ListarOrdenRequestDTO;
import org.core.otass.application.dto.MessageDTO;
import org.core.otass.application.dto.OrdenListadoDTO;
import org.core.otass.application.dto.OrdenTrabajoCancelarRequestDTO;
import org.core.otass.application.dto.OrdenTrabajoCerrarRequestDTO;
import org.core.otass.application.dto.OrdenTrabajoColorRangoDTO;
import org.core.otass.application.dto.OrdenTrabajoDTO;
import org.core.otass.application.dto.OrdenTrabajoFiltroDTO;
import org.core.otass.application.dto.OrdenTrabajoListadoDTO;
import org.core.otass.application.dto.RegistrarOrdenTrabajoDTO;
import org.core.otass.application.dto.ordenes.AsignarOrdenHijaRequestDTO;
import org.core.otass.application.dto.ordenes.OrdenTrabajoReferenciaDTO;
import org.core.otass.application.dto.ordenes.OrdenTrabajoReferenciaRequestDTO;
import org.core.otass.application.service.OrdenTrabajoCuadrillaService;
import org.core.otass.application.service.OrdenTrabajoService;
import org.core.otass.application.util.Constantes;
import org.core.otass.infrastructure.persistence.entity.OrdenTrabajoCuadrillaEntity;
import org.core.otass.infrastructure.persistence.repository.JpaOrdenTrabajoCuadrillaRepository;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/ordenes-trabajo")
@RequiredArgsConstructor
@Tag(name = "Órdenes de Trabajo", description = "Operaciones relacionadas a órdenes de trabajo")
public class OrdenTrabajoController {

    private final OrdenTrabajoService service;
    private final OrdenTrabajoCuadrillaService servicecuadrilla;
    private final JpaOrdenTrabajoCuadrillaRepository repository;

    @PostMapping("/listar")
    @Operation(summary = "Listar órdenes de trabajo paginadas")
    public ResponseEntity<?> listar(@Valid @RequestBody ListarOrdenRequestDTO request) {
        return ResponseEntity.ok(service.listarOrdenesTrabajoConFiltros(request));
    }

    @PostMapping("/listarPaginado")
    @Operation(summary = "Listar órdenes de trabajo paginadas")
    public ResponseEntity<?> listarPaginado(@Valid @RequestBody ListarOrdenRequestDTO request) {
        Page<OrdenListadoDTO> pagina = service.listarOrdenesTrabajoConFiltrosPaginado(request);

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("datos", pagina.getContent());

        Map<String, Object> paginacion = new HashMap<>();
        paginacion.put(Constantes.PAGINA_ACTUAL, pagina.getNumber() + 1);
        paginacion.put(Constantes.POR_PAGINA, pagina.getSize());
        paginacion.put(Constantes.TOTAL_ITEMS, pagina.getTotalElements());
        paginacion.put("total_paginas", pagina.getTotalPages());
        paginacion.put(Constantes.TIENE_PAGINA_SIGUIENTE, pagina.hasNext());
        paginacion.put(Constantes.TIENE_PAGINA_ANTERIOR, pagina.hasPrevious());

        respuesta.put(Constantes.PAGINACION, paginacion);

        return ResponseEntity.ok(respuesta);
    }
    

    @PostMapping
    @Operation(summary = "Registrar una nueva orden de trabajo")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<?> registrar(@Valid @RequestBody RegistrarOrdenTrabajoDTO request) {
        String numeroOrdenCreada = service.registrarOrden(request);
        Map<String, String> response = new HashMap<>();
        response.put("numeroOrden", numeroOrdenCreada);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/consultar")
    @Operation(summary = "Consultar orden de trabajo por numero orden")
    public ResponseEntity<?> consultarOrdenPorNumeroOrden(@RequestBody ConsultarOrdenDTO request) {
        OrdenTrabajoDTO orden = service.obtenerPorNumeroOrden(request.getNumeroOrden(), request.getEpsId());
        return ResponseEntity.ok(orden);
    }

    @GetMapping("/color-rango/{epsId}")
    @Operation(summary = "Listar órdenes de trabajo por color y rango")
    @ApiResponse(responseCode = "200", description = "Órdenes de trabajo obtenidas correctamente")
    public ResponseEntity<?> obtenerOrdenesColorRango(@PathVariable Integer epsId) {
        List<OrdenTrabajoColorRangoDTO> ordenes = service.obtenerOrdenesColorRango(epsId);
        return ResponseEntity.ok(ordenes);
    }

    @PostMapping("/asignar/filtro")
    @Operation(summary = "Filtrar órdenes de trabajo")
    @ApiResponse(responseCode = "200", description = "Órdenes de trabajo filtradas correctamente")
    public ResponseEntity<?> filtrar(@Valid @RequestBody OrdenTrabajoFiltroDTO request) {
        Page<OrdenTrabajoListadoDTO> pagina = service.listarAsignacionOrdenesTrabajoConFiltros(request);

        Map<String, Object> response = new HashMap<>();
        response.put("content", pagina.getContent()); // Lista de órdenes filtradas
        response.put("totalItems", pagina.getTotalElements()); // Total de elementos para frontend

        return ResponseEntity.ok(response);
    }

    @PostMapping("/cancelar")
    @Operation(summary = "Cancelar una orden de trabajo")
    @ApiResponse(responseCode = "200", description = "Orden de trabajo cancelada correctamente")
    public ResponseEntity<?> cancelarOrdenTrabajo(@Valid @RequestBody OrdenTrabajoCancelarRequestDTO request) {
        MessageDTO response = service.cancelarOrdenTrabajo(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/cerrar")
    @Operation(summary = "Cerrar una orden de trabajo")
    @ApiResponse(responseCode = "200", description = "Orden de trabajo cerrada correctamente")
    public ResponseEntity<?> cerrarOrdenTrabajo(@Valid @RequestBody OrdenTrabajoCerrarRequestDTO request) {
        MessageDTO response = service.cerrarOrdenTrabajo(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/app/estado/actualizar")
    @Operation(summary = "Cerrar una orden de trabajo desde app")
    @ApiResponse(responseCode = "200", description = "Orden de trabajo cerrada correctamente")
    public ResponseEntity<?> actualizarEstadoOrdenTrabajoApp(
        @RequestPart("model") String model,
        @RequestPart(value = "firmas", required = false) List<MultipartFile> firmas) {
        return service.actualizarEstadoOrdenTrabajoApp(model, firmas);
    }

    @PostMapping("/reemplazarExcelPadron")
    @Operation(summary = "Reemplazar el Excel de un Padrón")
    @ApiResponse(responseCode = "200", description = "Excel de padrón reemplazado correctamente")
    public ResponseEntity<?> reemplazarExcelPadron(  @RequestPart("model") String dtoString,
            @RequestPart(value = "file", required = false) MultipartFile archivo) {

     ObjectMapper objectMapper = new ObjectMapper();
             log.info("JSON recibido como String: {}", dtoString);
  
     try {
       
        OrdenTrabajoCerrarRequestDTO dto = objectMapper.readValue(dtoString, OrdenTrabajoCerrarRequestDTO.class);
        OrdenTrabajoCuadrillaEntity cuadrilla = repository.findByOrdenTrabajo_IdAndEsEliminadoFalse(dto.getOrdenTrabajoId());
        if (cuadrilla == null) {
                return ResponseEntity.badRequest().body(new MessageDTO("No se encontró la cuadrilla para la orden."));
            }

            if (archivo != null && !archivo.isEmpty()) {
                servicecuadrilla.guardarAdjuntos(archivo, cuadrilla);
            }

        MessageDTO response = new MessageDTO("Archivo reemplazado correctamente.");
        return ResponseEntity.ok(response);
         } catch (Exception e) {
            log.error("Error al parsear cuadrilla JSON: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(new MessageDTO("Error al procesar el JSON de cuadrilla."));
        }
    }

    @PostMapping("/referencias/buscar-candidatas")
    @Operation(summary = "Buscar órdenes de trabajo candidatas para asignar a una orden principal")
    @ApiResponse(responseCode = "200", description = "Órdenes de trabajo candidatas obtenidas correctamente")
    public ResponseEntity<List<OrdenTrabajoReferenciaDTO>> buscarCandidatasParaAsignar(@RequestBody OrdenTrabajoReferenciaRequestDTO request) {

        List<OrdenTrabajoReferenciaDTO> candidatas = 
                service.buscarCandidatasParaAsignar(request.getValor(), request.getIdPrincipal());

        return ResponseEntity.ok(candidatas);
    }

    @PostMapping("/referencias/asignar-hija")
    @Operation(summary = "Asignar una orden hija a una orden principal")
    @ApiResponse(responseCode = "200", description = "Orden hija asignada correctamente")
    public ResponseEntity<MessageDTO> asignarOrdenHija(@RequestBody AsignarOrdenHijaRequestDTO request) {
        service.asignarOrdenHija(request.getIdPrincipal(), request.getIdHija());
        MessageDTO response = new MessageDTO("Orden hija asignada correctamente");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/referencias/remover-hija")
    @Operation(summary = "Remover una orden hija de su orden principal")
    @ApiResponse(responseCode = "200", description = "Orden hija removida correctamente")
    public ResponseEntity<MessageDTO> desasignarOrdenHija(@RequestBody AsignarOrdenHijaRequestDTO request) {
        service.desasignarOrdenHija(request.getIdHija());
        MessageDTO response = new MessageDTO("Orden hija removida correctamente");
        return ResponseEntity.ok(response);
    }
    
}
