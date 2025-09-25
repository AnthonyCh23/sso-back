package org.core.otass.infrastructure.controller;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.core.otass.application.dto.MessageDTO;
import org.core.otass.application.dto.catastro.ActivoInfraestructuraDTO;
import org.core.otass.application.dto.catastro.AdjuntoCatastroActivoResponseDTO;
import org.core.otass.application.dto.catastro.CatalogoValoresDTO;
import org.core.otass.application.dto.catastro.CatastroActivoRequestDTO;
import org.core.otass.application.dto.catastro.CatastroEstadoRequestDTO;
import org.core.otass.application.dto.catastro.EpsActivoRequestDTO;
import org.core.otass.application.dto.catastro.ListaCatastroRequestDTO;
import org.core.otass.application.dto.catastro.CatastroListadoDTO;
import org.core.otass.application.dto.catastro.DatosActivosCatastroDTO;
import org.core.otass.application.service.ActivoService;
import org.core.otass.application.util.Constantes;
import org.core.otass.infrastructure.persistence.entity.CatastroActivoEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpStatus;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.data.domain.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/catastro/infraestructura")
@RequiredArgsConstructor
@Tag(name = "Catastro", description = "Operaciones relacionadas con los activos de catastro")
public class ActivoInfraestructuraController {

    private final ActivoService activoService;

    @PostMapping("/activos")
    @Operation(
        summary = "Listar activos de infraestructura por EPS",
        description = "Obtiene los activos principales por EPS con su configuración, tipos y valores de material"
    )
    @ApiResponse(responseCode = "200", description = "Activos obtenidos correctamente")
    public ResponseEntity<List<ActivoInfraestructuraDTO>> listarActivosPorEps(@RequestBody EpsActivoRequestDTO request) {
        List<ActivoInfraestructuraDTO> activos = activoService.obtenerActivosPorEpsId(request.getEpsId(), request.getTipoActivoId());
        return ResponseEntity.ok(activos);
    }


    @PostMapping("/listarCatalogos")
    @Operation(summary = "Listar catálogo técnico por EPS", description = "Obtiene catálogos agrupados con sus subtipos según EPS")
    public ResponseEntity<List<CatalogoValoresDTO>> obtenerCatalogos(@RequestBody EpsActivoRequestDTO request) {
        List<CatalogoValoresDTO> resultado = activoService.obtenerCatalogosTecnicosPorEpsId(request.getEpsId());
        return ResponseEntity.ok(resultado);
    }

    @PostMapping("/registrar")
    @Operation(summary = "Registrar activos en lote con evidencias opcionales")
    @ApiResponse(responseCode = "200", description = "Activos registrados correctamente")
    public ResponseEntity<?> registrarCatastroActivo(
            @RequestPart("model") String model,
            @RequestPart(value = "evidencias", required = false) List<MultipartFile> evidencias) {

        try {
            // Configurar ObjectMapper para leer fechas y evitar fallos por propiedades
            // desconocidas
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            mapper.setDateFormat(new SimpleDateFormat("yyyy/MM/dd HH:mm:ss"));
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

            // Deserializar el JSON en una lista de DTOs
            List<CatastroActivoRequestDTO> requestList = mapper.readValue(
                    model,
                    new TypeReference<List<CatastroActivoRequestDTO>>() {
                    });

            // Procesar cada DTO - si uno falla, se lanza excepción y revierte
            for (CatastroActivoRequestDTO dto : requestList) {
                CatastroActivoEntity registro = activoService.registrarCatastroActivo(dto);
                activoService.guardarEvidenciasSiExisten(evidencias, registro, dto.getEpsId());
            }

            return ResponseEntity.ok(new MessageDTO("Activos registrados correctamente"));

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageDTO("Error al registrar activos: " + e.getMessage()));
        }
    }

    @PostMapping("/listarPaginado")
    @Operation(summary = "Listar activos de infraestructura", description = "Obtiene una lista de activos de infraestructura")
    public ResponseEntity<?> listarActivos(@Valid @RequestBody ListaCatastroRequestDTO filtro) {
        Page<CatastroListadoDTO> pagina = activoService.listarCatastrosActivos(filtro);
        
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

    @PostMapping("/modificarEstado")
    public ResponseEntity<?> modificarEstadoCatastro(@RequestBody CatastroEstadoRequestDTO request) {
        try {
            MessageDTO respuesta = activoService.modificarEstadoCatastroActivo(request);
            return ResponseEntity.ok(respuesta);
        } catch (Exception e) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageDTO("Error al modificar estado: " + e.getMessage()));
        }
    }

    @PostMapping("/verDatos")
    @Operation(summary = "Ver datos de catastro por ID", description = "Obtiene los datos detallados de un catastro específico por su ID")
    public ResponseEntity<?> verDatosCatastro(@RequestBody CatastroEstadoRequestDTO request) {
        DatosActivosCatastroDTO datos = activoService.obtenerDatosCatastro(request);
        return ResponseEntity.ok(datos);
    }

    @PostMapping("/verDatosAdjuntos")
    public ResponseEntity<AdjuntoCatastroActivoResponseDTO> consultarAdjuntosPorCatastroActivo(@RequestBody CatastroEstadoRequestDTO request) {
        var response = activoService.consultarAdjuntosPorCatastroActivo(request);
        return ResponseEntity.ok(response);
    }
}