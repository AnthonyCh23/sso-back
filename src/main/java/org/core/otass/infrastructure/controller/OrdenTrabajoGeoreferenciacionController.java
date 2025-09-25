package org.core.otass.infrastructure.controller;

import java.time.OffsetDateTime;

import org.core.otass.application.dto.ActualizarGeoreferenciacionDTO;
import org.core.otass.application.dto.GeoreferenciacionDTO;
import org.core.otass.application.dto.SuccessResponseDTO;
import org.core.otass.application.service.OrdenTrabajoGeoreferenciacionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/orden-trabajo-georeferenciacion")
@Tag(name = "Georreferenciación", description = "Operaciones relacionadas con la georreferenciación de órdenes de trabajo")
public class OrdenTrabajoGeoreferenciacionController {

    private final OrdenTrabajoGeoreferenciacionService service;

    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Georreferenciación actualizada correctamente"),
        @ApiResponse(responseCode = "404", description = "Orden de trabajo no encontrada", content = @Content),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    @PutMapping("/{id}/{codModulo}")
    @Operation(summary = "Actualizar georreferenciación de una orden de trabajo", description = "Este endpoint permite actualizar los campos relacionados con la georreferenciación de una orden de trabajo específica.")
    public ResponseEntity<?> actualizarGeoreferenciacion(
            @PathVariable Integer id,
            @PathVariable String codModulo,
            @RequestBody ActualizarGeoreferenciacionDTO dto) {
        String mensaje = service.actualizarGeoreferenciacion(id,codModulo, dto);
         return ResponseEntity.ok(new SuccessResponseDTO<>(
            OffsetDateTime.now(),
            HttpStatus.OK.value(),
            "Operación exitosa.",
            mensaje));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener georreferenciación de una orden de trabajo", description = "Este endpoint permite obtener los campos relacionados con la georreferenciación de una orden de trabajo específica.")
    public ResponseEntity<?> obtenerGeoreferenciacion(@PathVariable Integer id) {
        GeoreferenciacionDTO georeferenciacion = service.obtenerGeoreferenciacion(id);
        return ResponseEntity.ok(georeferenciacion);
    }
}
