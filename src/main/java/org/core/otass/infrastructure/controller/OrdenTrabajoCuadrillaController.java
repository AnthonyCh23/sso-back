package org.core.otass.infrastructure.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.core.otass.application.dto.AdjuntoOrdenTrabajoCuadrillaResponseDTO;
import org.core.otass.application.dto.DatosAdjuntoDTO;
import org.core.otass.application.dto.GuardarAdjuntosResultadoDTO;
import org.core.otass.application.dto.MessageDTO;
import org.core.otass.application.dto.OrdenRutaDTO;
import org.core.otass.application.dto.OrdenTrabajoCuadrillaRequestDTO;
import org.core.otass.application.dto.OrdenTrabajoCuadrillaResponseDTO;
import org.core.otass.application.dto.PersonalPorcentajeDTO;
import org.core.otass.application.dto.ReasignacionRequestDTO;
import org.core.otass.application.dto.ReasignacionResponseDTO;
import org.core.otass.application.dto.RutaCuadrillaResponseDTO;
import org.core.otass.application.service.AdjuntoOrdenTrabajoCuadrillaService;
import org.core.otass.application.service.OrdenTrabajoCuadrillaService;

import org.core.otass.infrastructure.persistence.entity.OrdenTrabajoCuadrillaEntity;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cuadrilla-orden")
@Tag(name = "CuadrillaOrden", description = "Operaciones relacionadas con la cuadrilla y orden de trabajo") 
public class OrdenTrabajoCuadrillaController {

    private final OrdenTrabajoCuadrillaService service;
    private final AdjuntoOrdenTrabajoCuadrillaService adjuntoService;

    @GetMapping("historialOrdenes/{nCuadrillaId}")
    @Operation(summary = "Obtiene órdenes por cuadrilla")
    @ApiResponse(responseCode = "200", description = "Órdenes obtenidas correctamente")
    public ResponseEntity<List<OrdenRutaDTO>> obtenerOrdenesPorCuadrilla(@PathVariable Integer nCuadrillaId) {
        List<OrdenRutaDTO> ordenes = service.obtenerOrdenesPorCuadrilla(nCuadrillaId);
        return ResponseEntity.ok(ordenes);
    }

    @GetMapping("rutaCuadrilla/{nCuadrillaId}")
    @Operation(summary = "Obtiene ruta por cuadrilla")
    @ApiResponse(responseCode = "200", description = "Ruta obtenida correctamente")
    public ResponseEntity<List<RutaCuadrillaResponseDTO>> obtenerRutaPorCuadrilla(@PathVariable Integer nCuadrillaId,
                                                                                    @RequestParam LocalDate fecDesde,
                                                                                    @RequestParam LocalDate fecHasta) {
        List<RutaCuadrillaResponseDTO> rutasAgrupadas = service.obtenerRutaPorCuadrilla(nCuadrillaId, fecDesde, fecHasta);
        return ResponseEntity.ok(rutasAgrupadas);
    }
    
    @GetMapping("porcentaje/{personalId}")
    @Operation(summary = "Obtiene porcentaje por personal")
    @ApiResponse(responseCode = "200", description = "Porcentaje obtenido correctamente")
    public ResponseEntity<PersonalPorcentajeDTO> obtenerPorcentajePorPersonal(@PathVariable Integer personalId) {
        PersonalPorcentajeDTO porcentaje = service.obtenerPorcentajeOrdenes(personalId);
        return ResponseEntity.ok(porcentaje);
    }

    @PostMapping("/asignar/manual")
    @Operation(summary = "Registra una nueva relación OrdenTrabajo-Cuadrilla")
    @ApiResponse(responseCode = "200", description = "Registro exitoso")
    public ResponseEntity<MessageDTO> registrarOrdenTrabajoCuadrilla(
        @RequestPart("model") String dtoString,
        @RequestPart(value = "file", required = false) MultipartFile archivo) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

            JavaTimeModule module = new JavaTimeModule();
            module.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(formatter));
            objectMapper.registerModule(module);
            objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

            OrdenTrabajoCuadrillaRequestDTO dto = objectMapper.readValue(dtoString, OrdenTrabajoCuadrillaRequestDTO.class);
    
            OrdenTrabajoCuadrillaEntity cuadrillaEntity = service.registrarOrdenTrabajoCuadrilla(dto);
    
            if (archivo != null && !archivo.isEmpty()) {
                service.guardarAdjuntos(archivo, cuadrillaEntity);
            } else {
                log.info("No se recibieron archivo.");
            }
         
            return ResponseEntity.ok(new MessageDTO("La asignación de la orden N° " + cuadrillaEntity.getOrdenTrabajo().getNumeroOrden() +
                " fue asignada con éxito."));
        } catch (Exception e) {
            log.error("Error al parsear cuadrilla JSON: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(new MessageDTO("Error al procesar el JSON de cuadrilla."));
        }
    }

    @PostMapping("/asignar/masivo")
    @Operation(summary = "Registra una nueva relación OrdenTrabajo-Cuadrilla de forma masiva")
    @ApiResponse(responseCode = "200", description = "Registro masivo exitoso")
    public ResponseEntity<MessageDTO> registroMasivoOrdenTrabajoCuadrilla(@RequestBody OrdenTrabajoCuadrillaRequestDTO dto) {
        return ResponseEntity.ok(service.registroMasivoOrdenTrabajoCuadrilla(dto));
    }

    @PostMapping("/reasignar/manual")
    @Operation(summary = "Reasigna orden de trabajo a cuadrilla")
    @ApiResponse(responseCode = "200", description = "Orden reasignada correctamente")
    public ResponseEntity<?> reasignarOrdenTrabajoACuadrillaManual(@RequestBody OrdenTrabajoCuadrillaRequestDTO dto) {
        ReasignacionResponseDTO response = service.reasignacionOrdenesACuadrillaManual(dto);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reasignar")
    @Operation(summary = "Reasigna orden de trabajo a cuadrilla")
    @ApiResponse(responseCode = "200", description = "Orden reasignada correctamente")
    public ResponseEntity<?> reasignarOrdenTrabajoACuadrillaMasivo(@RequestBody ReasignacionRequestDTO request) {
        ReasignacionResponseDTO response = service.reasignacionOrdenesACuadrillaMasiva(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/consultar")
    @Operation(summary = "Consulta orden de trabajo por cuadrilla")
    @ApiResponse(responseCode = "200", description = "Consulta realizada correctamente")
    public ResponseEntity<?> consultarOrdenTrabajoPorCuadrilla(@RequestBody OrdenTrabajoCuadrillaRequestDTO request) {
        OrdenTrabajoCuadrillaResponseDTO response = service.obtenerOrdenTrabajoCuadrilla(request.getOrdenTrabajoId());
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/guardar-adjuntos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Guardar imágenes de orden de trabajo - cuadrilla", description = "Permite subir imágenes para una combinación de orden de trabajo y cuadrilla.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Adjuntos registrados correctamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    public ResponseEntity<?> guardarAdjuntos(
            @RequestPart("data") String dataJson,
            @RequestPart("imagenes") List<MultipartFile> imagenes) {

        try {
            ObjectMapper mapper = new ObjectMapper();
            DatosAdjuntoDTO data = mapper.readValue(dataJson, DatosAdjuntoDTO.class);

            GuardarAdjuntosResultadoDTO resultado = adjuntoService.procesarAdjuntos(data.getOrdenTrabajoId(), data.getCuadrillaId(), imagenes);

            return ResponseEntity.ok(resultado);
        } catch (Exception e) {
            log.error("Error al procesar adjuntos: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(new MessageDTO("Error al registrar las imágenes."));
        }
    }

    @PostMapping("/consultar-adjuntos")
    @Operation(summary = "Consulta adjuntos de orden de trabajo por cuadrilla")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Consulta realizada correctamente"),
        @ApiResponse(responseCode = "404", description = "No se encontraron adjuntos para la orden de trabajo y cuadrilla especificadas")
    })
    public ResponseEntity<AdjuntoOrdenTrabajoCuadrillaResponseDTO> consultarAdjuntosPorOrdenTrabajo(@RequestBody DatosAdjuntoDTO request) {
        var response = adjuntoService.consultarAdjuntosPorOrdenTrabajo(request.getOrdenTrabajoId(), request.getCuadrillaId());
        return ResponseEntity.ok(response);
    }


     @PostMapping("/consultar-excel")
    @Operation(summary = "Consulta adjuntos de orden de trabajo por cuadrilla")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Consulta realizada correctamente"),
        @ApiResponse(responseCode = "404", description = "No se encontraron adjuntos para la orden de trabajo y cuadrilla especificadas")
    })
    public ResponseEntity<AdjuntoOrdenTrabajoCuadrillaResponseDTO> consultarExcelPorOrdenTrabajo(@RequestBody DatosAdjuntoDTO request) {
        var response = adjuntoService.consultarExcelPorOrdenTrabajo(request.getOrdenTrabajoId(), request.getCuadrillaId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/eliminar-adjunto")
    @Operation(summary = "Elimina un adjunto de orden de trabajo por cuadrilla")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Adjunto eliminado correctamente"),
        @ApiResponse(responseCode = "404", description = "Adjunto no encontrado")
    })
    public ResponseEntity<MessageDTO> eliminarAdjuntosPorId(@RequestBody DatosAdjuntoDTO request) {
        adjuntoService.eliminarAdjuntosPorId(request.getAdjuntoId());
        return ResponseEntity.ok(new MessageDTO("Adjunto eliminado correctamente."));
    }
    
}