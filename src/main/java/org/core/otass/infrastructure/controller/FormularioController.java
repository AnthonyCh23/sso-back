package org.core.otass.infrastructure.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.core.otass.application.dto.ApiResponseDTO;
import org.core.otass.application.dto.EpsIdRequestDTO;
import org.core.otass.application.dto.FormularioCopiaRequestDTO;
import org.core.otass.application.dto.FormularioDTO;
import org.core.otass.application.dto.FormularioListaResponseDTO;
import org.core.otass.application.dto.FormularioRequestDTO;
import org.core.otass.application.dto.FormularioResponseDTO;
import org.core.otass.application.dto.MessageDTO;
import org.core.otass.application.dto.TipoCampoListaDTO;
import org.core.otass.application.service.FormularioService;
import org.core.otass.application.util.Constantes;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/formularios")
@RequiredArgsConstructor
@Tag(name = "Formulario", description = "Operaciones relacionadas con formularios")
public class FormularioController {

    private final FormularioService formularioService;

    @PostMapping("/listar")
    @Operation(summary = "Listar formularios por EPS", description = "Obtiene una lista de formularios asociados a una EPS específica")
    @ApiResponse(responseCode = "200", description = "Lista de formularios obtenida correctamente")
    public ResponseEntity<List<FormularioResponseDTO>> listarFormularios(@RequestBody EpsIdRequestDTO epsIdRequest) {
        List<FormularioResponseDTO> formularios = formularioService.obtenerFormulariosPorEpsId(epsIdRequest.getEpsId());
        return ResponseEntity.ok(formularios);
    }

    @PostMapping("/listarCampo")
    @Operation(summary = "Listar tipos de campos de pregunta por EPS", description = "Obtiene una lista de tipos de campos asociados a una EPS específica")
    @ApiResponse(responseCode = "200", description = "Lista de tipos de campos obtenida correctamente")
    public ResponseEntity<?> listaTipoCampoPreguntaEps(@RequestBody EpsIdRequestDTO epsIdRequest) {
        List<TipoCampoListaDTO> tipoCampos = formularioService.listaTipoCampoPreguntaEps(epsIdRequest.getEpsId());
        return ResponseEntity.ok(tipoCampos);
    }

    @PostMapping
    @Operation(summary = "Crear formulario completo")
    public ResponseEntity<Integer> crearFormulario(@RequestBody FormularioDTO dto) {
        Integer id = formularioService.crearFormulario(dto);
        return ResponseEntity.ok(id);
    }

    @PostMapping("/copiar")
    @Operation(summary = "Copiar formulario completo")
    public ResponseEntity<?> copiarFormulario(@RequestBody FormularioCopiaRequestDTO requestDTO) {
        Integer id = formularioService.copiarFormulario(requestDTO);

        if (id == null) {
            return ResponseEntity.status(400)
                    .body(new MessageDTO("Error al copiar el formulario. Verifique los datos."));
        }
        return ResponseEntity.ok(new MessageDTO("Formulario copiado con éxito. ID: " + id));
    }

    @GetMapping("/{formularioId}")
    @Operation(summary = "Obtener formulario por ID")
    public ResponseEntity<FormularioDTO> obtenerPorId(@PathVariable Integer formularioId) {
        FormularioDTO dto = formularioService.obtenerFormularioPorId(formularioId);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/por-tipo-servicio/{tipoServicioId}")
    @Operation(summary = "Obtener formulario por tipo de servicio", description = "Obtiene un formulario asociado a un tipo de servicio específico")
    @ApiResponse(responseCode = "200", description = "Formulario obtenido correctamente")
    public ResponseEntity<FormularioDTO> obtenerFormularioPorTipoServicio(@PathVariable Integer tipoServicioId) {
        FormularioDTO dto = formularioService.obtenerFormularioPorTipoServicio(tipoServicioId);
        return ResponseEntity.ok(dto);
    }


    @GetMapping("/por-orden-trabajo/{ordenTrabajoId}")
    @Operation(summary = "Obtener formulario por orden de trabajo", description = "Obtiene un formulario asociado a una orden de trabajo específica")
    @ApiResponse(responseCode = "200", description = "Formulario obtenido correctamente")
    public ResponseEntity<FormularioDTO> obtenerFormularioPorOrdenTrabajo(@PathVariable Integer ordenTrabajoId) {
        FormularioDTO dto = formularioService.obtenerFormularioPorOrdenTrabajo(ordenTrabajoId);
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/listarPaginado")
    @Operation(summary = "Listar formularios por EPS", description = "Obtiene una lista de formularios paginado asociados a una EPS específica")
    @ApiResponse(responseCode = "200", description = "Lista de formularios obtenida correctamente")
    public ResponseEntity<?> listadoFormularioEpsPaginado(@Valid @RequestBody FormularioRequestDTO request) {
        Page<FormularioListaResponseDTO> formularios = formularioService.findAllFormularioEpsPaginado(
                request.getEpsId(),
                request.getFechaInicio(),
                request.getFechaFin(),
                request.getUsuarioId(),
                request.getPagina(),
                request.getTamanioPagina());

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("datos", formularios.getContent());

        Map<String, Object> paginacion = new HashMap<>();
        paginacion.put(Constantes.PAGINA_ACTUAL, formularios.getNumber());
        paginacion.put(Constantes.POR_PAGINA, formularios.getSize());
        paginacion.put(Constantes.TOTAL_ITEMS, formularios.getTotalElements());
        paginacion.put("total_paginas", formularios.getTotalPages());
        paginacion.put(Constantes.TIENE_PAGINA_SIGUIENTE, formularios.hasNext());
        paginacion.put(Constantes.TIENE_PAGINA_ANTERIOR, formularios.hasPrevious());

        respuesta.put(Constantes.PAGINACION, paginacion);

        return ResponseEntity.ok(respuesta);
    }

    @PutMapping("/{formularioId}")
    @Operation(summary = "Modificar formulario completo")
    public ResponseEntity<Integer> modificarFormulario(
            @PathVariable Integer formularioId,
            @RequestBody FormularioDTO dto) {
        Integer id = formularioService.modificarFormulario(formularioId, dto);
        return ResponseEntity.ok(id);
    }

    @DeleteMapping("/{formularioId}")
    @Operation(summary = "Eliminar formulario lógicamente")
    public ResponseEntity<ApiResponseDTO<String>> eliminarFormulario(@PathVariable Integer formularioId) {
        String resultado = formularioService.eliminarFormularioLogico(formularioId);
        return ResponseEntity.ok(new ApiResponseDTO<>(LocalDateTime.now(), 200, "Operación exitosa", resultado));
    }
}
