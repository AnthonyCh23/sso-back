package org.core.otass.infrastructure.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

import org.core.otass.application.dto.ConsultaFormularioRespuestaDTO;
import org.core.otass.application.dto.MessageDTO;
import org.core.otass.application.dto.RespuestaFormularioDTO;
import org.core.otass.application.service.RespuestaFormularioService;
import org.core.otass.infrastructure.persistence.entity.RespuestaFormularioEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.http.MediaType;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/respuestas-formulario")
@Tag(name = "RespuestaFormulario", description = "Controlador para manejar respuestas de formularios")
public class RespuestaFormularioController {

    private final RespuestaFormularioService respuestaFormularioService;

    @PostMapping
    @Operation(summary = "Registrar respuestas de formulario")
    public ResponseEntity<?> guardarRespuestas(@RequestBody RespuestaFormularioDTO dto) {
        respuestaFormularioService.guardarRespuestas(dto);
        return ResponseEntity.ok(new MessageDTO("Respuestas registradas exitosamente."));
    }

    @PostMapping(value = "/con-adjuntos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Registrar respuestas de formulario con adjuntos")
    public ResponseEntity<?> guardarRespuestasConAdjuntos(
        @RequestPart("dto") String dtoJson,
        @RequestParam MultiValueMap<String, MultipartFile> fileMap
    ) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        RespuestaFormularioDTO dto = mapper.readValue(dtoJson, RespuestaFormularioDTO.class);

        List<RespuestaFormularioEntity> respuestasGuardadas = respuestaFormularioService.guardarRespuestas(dto);

        for (RespuestaFormularioEntity respuesta : respuestasGuardadas) {
            String key = "archivo_" + respuesta.getPregunta().getId(); // o el identificador que uses
            List<MultipartFile> files = fileMap.get(key);
            if (files != null && !files.isEmpty()) {
                respuestaFormularioService.guardarAdjuntosRespuesta(files, respuesta);
            }
        }

        return ResponseEntity.ok(new MessageDTO("Respuestas y adjuntos registrados exitosamente."));
    }
    
    @PutMapping
    @Operation(summary = "Editar respuestas de formulario")
    public ResponseEntity<?> editarRespuestas(@RequestBody RespuestaFormularioDTO dto) {
        respuestaFormularioService.editarRespuestas(dto);
        return ResponseEntity.ok(new MessageDTO("Respuestas editadas correctamente."));
    }


    @PutMapping(value = "/con-adjuntos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Editar respuestas de formulario con adjuntos")
    public ResponseEntity<?> editarRespuestasConAdjuntos(
        @RequestPart("dto") String dtoJson,
        @RequestParam MultiValueMap<String, MultipartFile> fileMap
    ) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        RespuestaFormularioDTO dto = mapper.readValue(dtoJson, RespuestaFormularioDTO.class);

        // Edita las respuestas (esto elimina y vuelve a guardar)
        List<RespuestaFormularioEntity> nuevasRespuestas = respuestaFormularioService.editarRespuestasConRetorno(dto);

        // Asocia los archivos a las nuevas respuestas por identificador
        for (RespuestaFormularioEntity respuesta : nuevasRespuestas) {
            String key = "archivo_" + respuesta.getPregunta().getId();
            List<MultipartFile> files = fileMap.get(key);
            if (files != null && !files.isEmpty()) {
                // 1. Elimina adjuntos anteriores (lógica y físicamente)
                respuestaFormularioService.eliminarAdjuntosAnteriores(respuesta);
                // 2. Guarda los nuevos adjuntos
                respuestaFormularioService.guardarAdjuntosRespuesta(files, respuesta);
            }
        }

        return ResponseEntity.ok(new MessageDTO("Respuestas y adjuntos editados correctamente."));
    }


    @GetMapping("/respuestas")
    @Operation(summary = "Obtener respuestas de formulario por orden de trabajo y formulario")
    public ResponseEntity<ConsultaFormularioRespuestaDTO> obtenerRespuestas(
            @RequestParam Integer idOrdenTrabajo,
            @RequestParam Integer idFormulario) {

        ConsultaFormularioRespuestaDTO dto = respuestaFormularioService
                .obtenerRespuestas(idOrdenTrabajo, idFormulario);

        return ResponseEntity.ok(dto);
    }
}
