package org.core.otass.infrastructure.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.core.otass.application.dto.ApiResponseDTO;
import org.core.otass.application.dto.MessageDTO;
import org.core.otass.application.dto.TipoServicioCnFormuDTO;
import org.core.otass.application.dto.TipoServicioDataRequestDto;
import org.core.otass.application.dto.TipoServicioListadoDTO;
import org.core.otass.application.dto.TipoServicioRequestDTO;
import org.core.otass.application.service.TipoServicioService;
import org.core.otass.application.util.Constantes;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/tipoServicio")
@Tag(name = "Tipo de servicios", description = "Operaciones relacionadas a los tipos de servicios")
public class TipoServicioController {
    private final TipoServicioService tipoServicioService;

    @PostMapping("/listarPaginado")
    @Operation(summary = "Obtiene una lista de tipo de servicio de acciones paginada", description = "Este endpoint permite obtener una lista de tipo de servicio de acciones con paginación, filtrando por tipo de cuadrilla y formulario.")
    public ResponseEntity<?> tipoServicioListadoPaginado(@Valid @RequestBody TipoServicioRequestDTO request) {
        Page<TipoServicioListadoDTO> pagina = tipoServicioService.tipoServicioListadoPaginado(
                request.getEpsId(),
                request.getTipoCuadrillaId(),
                request.getFormularioId(),
                request.getPagina(),
                request.getTamanioPagina());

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

    @PostMapping("/tipoServFormulario")
    @Operation(summary = "Obtiene la lista de tipo de servicio al que se le ah asignado el formulario", description = "Este endpoint permite obtener una lista de tipo de servicio a las cuales se les ah asignado el formulario seleccionado")
    public ResponseEntity<?> lstTipoServicioCnFormu(@RequestBody TipoServicioRequestDTO request) {
        List<TipoServicioCnFormuDTO> respuesta=tipoServicioService.lstTipoServicioCnFormu(request);
        return ResponseEntity.ok(respuesta); 
    }

    @PostMapping("/tipoServSinFormulario")
    @Operation(summary = "Obtiene la lista de tipo de servicio sin formulario asignado", description = "Este endpoint permite obtener una lista de tipo de servicio sin formulario asignado")
    public ResponseEntity<?> lstTipoServicioSinFormu(@RequestBody TipoServicioRequestDTO request) {
        List<TipoServicioCnFormuDTO> respuesta=tipoServicioService.lstTipoServicioSinFormu(request);
        return ResponseEntity.ok(respuesta); 
    }

    @PostMapping("/guardar")
    public ResponseEntity<?> guardarTipoServicio(@RequestBody TipoServicioDataRequestDto dto) {
        tipoServicioService.guardarTipoServicio(dto);
        return ResponseEntity.ok(new MessageDTO("Tipo de servicio guardado correctamente."));
    }

    @DeleteMapping("/eliminarTipoServicio")
    public ResponseEntity<?> eliminarTipoServicio(@RequestBody TipoServicioDataRequestDto request) {
        tipoServicioService.eliminarTipoServicio(request.getId());
        return ResponseEntity.ok(new MessageDTO("Tipo de servicio eliminado correctamente."));
    }

    @PostMapping("/asignar-formulario")
    public ResponseEntity<?> asignarFormularioTipoServicio(@RequestBody TipoServicioDataRequestDto dto) {
        String mensaje = tipoServicioService.asignarFormularioTipoServicio(dto.getId(), dto.getIdFormulario());
        return ResponseEntity.ok(new ApiResponseDTO<>(LocalDateTime.now(), 200, "Operación exitosa", mensaje));
    }
}

