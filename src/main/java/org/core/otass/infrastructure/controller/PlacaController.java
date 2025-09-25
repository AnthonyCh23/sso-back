package org.core.otass.infrastructure.controller;

import java.util.List;

import org.core.otass.application.dto.EpsIdRequestDTO;
import org.core.otass.application.dto.PlacaDTO;
import org.core.otass.application.dto.PlacaFiltroRequestDTO;
import org.core.otass.application.dto.placa.PlacaCodigoDTO;
import org.core.otass.application.service.PlacaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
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
@RequestMapping("/api/placas")
@Tag(name = "Placa", description = "Operaciones relacionadas con las placas de los vehículos")
public class PlacaController {

    private final PlacaService placaService;


    @PostMapping("/filtro")
    @Operation(summary = "Obtener lista de placas de vehículos", description = "Este endpoint permite obtener la lista de placas de vehículos según el EPS y el tipo de vehículo.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Placas obtenidas correctamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    public ResponseEntity<List<PlacaDTO>> obtenerPlacas(@RequestBody PlacaFiltroRequestDTO filtro) {
        return ResponseEntity.ok(
            placaService.obtenerPlacasPorEpsYTipoVehiculo(filtro.getEpsId(), filtro.getTipoVehiculoId())
        );
    }

    @PostMapping("/listar-numeros")
    @Operation(summary = "Listar números de código de placas", description = "Este endpoint permite listar los números de código de las placas de vehículos según el EPS.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Números de código obtenidos correctamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    public ResponseEntity<List<PlacaCodigoDTO>> listarNumerosCodigo(@RequestBody EpsIdRequestDTO request) {
        return ResponseEntity.ok(placaService.listarPlacasConCodigoNumerico(request.getEpsId()));
    }
}
