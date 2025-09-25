package org.core.otass.infrastructure.controller;

import org.core.otass.application.dto.CargoMantenimientoDTO;
import org.core.otass.application.dto.CargoRequestDTO;
import org.core.otass.application.dto.MessageDTO;
import org.core.otass.application.dto.SuccessResponseDTO;
import org.core.otass.application.service.CargoService;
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
@RequestMapping("/api/cargos")
@Tag(name = "Cargo", description = "Operaciones relacionadas con los cargos")
public class CargoController {

    private final CargoService cargoService;

    @PostMapping("/eps")
    @Operation(summary = "Listar cargos por EPS", description = "Este endpoint permite listar los cargos activos de una EPS.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cargos obtenidos correctamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    public ResponseEntity<?> listarCargosPorEps(@RequestBody CargoRequestDTO request) {
        return ResponseEntity.ok(cargoService.obtenerCargosPorEps(request.getEpsId()));
    }

    @PostMapping("/eps/mantenimiento/listacargos")
    @Operation(summary = "Listar cargos de mantenimiento por EPS", description = "Este endpoint permite dar mantenimiento a los cargos por EPS.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cargos de mantenimiento obtenidos correctamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    public ResponseEntity<?> listarCargosMantenimientoPorEps(@RequestBody CargoRequestDTO request) {
        return ResponseEntity.ok(cargoService.obtenerCargosMantenimientoPorEps(request.getEpsId()));
    }

    @PostMapping("/eps/mantenimiento/codigo")
    @Operation(summary = "Generar código del cargo", description = "Este endpoint genera y devuelve un código de cargo autogenerado para una EPS.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Código generado correctamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    public ResponseEntity<SuccessResponseDTO<String>> obtenerCodigoCargo(@RequestBody CargoRequestDTO request) {
        String codigo = cargoService.obtenerCodigoCargo(request.getEpsId());
        SuccessResponseDTO<String> response = new SuccessResponseDTO<>(
            java.time.OffsetDateTime.now(),
            200,
            "Código generado correctamente",
            codigo
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/eps/mantenimiento/verificarCargo")
    @Operation(summary = "Verificar existencia de cargo por nombre y EPS", description = "Este endpoint verifica si un cargo existe por su nombre y EPS.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Verificación realizada correctamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    public ResponseEntity<SuccessResponseDTO<Integer>> verificarExistenciaCargo(@RequestBody CargoRequestDTO request) {
        Integer existe = cargoService.verificarExistenciaCargo(request.getEpsId(), request.getNombre());
        SuccessResponseDTO<Integer> response = new SuccessResponseDTO<>(
            java.time.OffsetDateTime.now(),
            200,
            "Verificación realizada correctamente",
            existe
        );
        return ResponseEntity.ok(response);
    }

    @PutMapping("/eps/mantenimiento/registrarCargo")
    @Operation(summary = "Registrar cargo", description = "Este endpoint registra un nuevo cargo para una EPS.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cargo registrado correctamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    public ResponseEntity<?> registrarCargo(@RequestBody CargoMantenimientoDTO cargoDTO) {
        cargoService.registrarCargo(cargoDTO);
        return ResponseEntity.ok(new MessageDTO("Cargo registrado correctamente."));
    }

    @PutMapping("/eps/mantenimiento/editarCargo")
    @Operation(summary = "Editar cargo", description = "Este endpoint edita un cargo existente para una EPS.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Color editado correctamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    public ResponseEntity<?> editarCargo(@RequestBody CargoMantenimientoDTO cargoDTO) {
        cargoService.editarCargo(cargoDTO);
        return ResponseEntity.ok(new MessageDTO("Cargo editado correctamente."));
    }

    @DeleteMapping("/eps/mantenimiento/eliminarCargo")
    @Operation(summary = "Eliminar cargo", description = "Este endpoint elimina un cargo para una EPS.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cargo eliminado correctamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    public ResponseEntity<?> eliminarCargo(@RequestBody CargoRequestDTO request) {
        cargoService.eliminarCargo(request.getCodigoId());
        return ResponseEntity.ok(new MessageDTO("Cargo eliminado correctamente."));
    }
}


