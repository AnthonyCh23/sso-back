package org.core.otass.infrastructure.controller;

import java.util.List;

import org.core.otass.application.dto.ModoServicioDTO;
import org.core.otass.application.service.ModoServicioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/modo-servicio")
@Tag(name = "ModoServicio", description = "Operaciones relacionadas con el modo de servicio")
@ApiResponse(responseCode = "200", description = "Modo de servicio obtenido correctamente")
public class ModoServicioController {

    private final ModoServicioService modoServicioService;

    @GetMapping("/{epsId}")
    @Operation(summary = "Obtiene el modo de servicio por EPS")
    @ApiResponse(responseCode = "200", description = "Modo de servicio obtenido correctamente")
    @ApiResponse(responseCode = "400", description = "Error en la solicitud")
    @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    public ResponseEntity<?> obtenerPorEpsId(@PathVariable Integer epsId) {
        List<ModoServicioDTO> modos = modoServicioService.obtenerPorEpsId(epsId);
        return ResponseEntity.ok(modos);
    }
}
