package org.core.otass.infrastructure.controller;

import org.core.otass.application.dto.ColorDTO;
import org.core.otass.application.dto.ColorRequestDTO;
import org.core.otass.application.dto.MessageDTO;
import org.core.otass.application.dto.SuccessResponseDTO;
import org.core.otass.application.service.ColorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/colores")
@Tag(name = "Color", description = "Operaciones relacionadas con los colores")
public class ColorController {

    private final ColorService colorService;

    @PostMapping("/eps")
    @Operation(summary = "Listar colores por EPS", description = "Este endpoint permite listar los colores activos de una EPS.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Colores obtenidos correctamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    public ResponseEntity<?> listarColoresPorEps(@RequestBody ColorRequestDTO request) {
        return ResponseEntity.ok(colorService.obtenerColoresPorEps(request.getEpsId()));
    }

    @PostMapping("/codigo")
    @Operation(summary = "Generar código del color", description = "Este endpoint genera y devuelve un código de color autogenerado para una EPS.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Código generado correctamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    public ResponseEntity<SuccessResponseDTO<String>> obtenerCodigoColor(@RequestBody ColorRequestDTO request) {
        String codigo = colorService.obtenerCodigoColor(request.getEpsId());
        SuccessResponseDTO<String> response = new SuccessResponseDTO<>(
            java.time.OffsetDateTime.now(),
            200,
            "Código generado correctamente",
            codigo
        );
        return ResponseEntity.ok(response);
    }

    @PutMapping("/registrarColor")
    @Operation(summary = "Registrar color", description = "Este endpoint registra un nuevo color para una EPS.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Color registrado correctamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    public ResponseEntity<?> registrarColor(@RequestBody ColorDTO colorDTO) {
        colorService.registrarColor(colorDTO);
        return ResponseEntity.ok(new MessageDTO("Color registrado correctamente."));
    }

    @PutMapping("/editarColor")
    @Operation(summary = "Editar color", description = "Este endpoint edita un color existente para una EPS.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Color editado correctamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    public ResponseEntity<?> editarColor(@RequestBody ColorDTO colorDTO) {
        colorService.editarColor(colorDTO);
        return ResponseEntity.ok(new MessageDTO("Color editado correctamente."));
    }

    @DeleteMapping("/eliminarColor")
    @Operation(summary = "Eliminar color", description = "Este endpoint elimina un color para una EPS.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Color eliminado correctamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    public ResponseEntity<?> eliminarColor(@RequestBody ColorRequestDTO request) {
        colorService.eliminarColor(request.getCodigoId());
        return ResponseEntity.ok(new MessageDTO("Color eliminado correctamente."));
    }

}
