package org.core.otass.infrastructure.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.core.otass.application.dto.EpsIdRequestDTO;
import org.core.otass.application.dto.mantenimiento.ActividadDTO;
import org.core.otass.application.dto.mantenimiento.FiltroProgramacionRequestDTO;
import org.core.otass.application.dto.mantenimiento.ListarCalendarioMantenimientoDTO;
import org.core.otass.application.dto.mantenimiento.ListarExcelMantenimientoDTO;
import org.core.otass.application.dto.mantenimiento.ListarExcelMantenimientoRequestDTO;
import org.core.otass.application.dto.mantenimiento.MantenimientoDetalleDTO;
import org.core.otass.application.dto.mantenimiento.MantenimientoDetalleRequestDTO;
import org.core.otass.application.dto.mantenimiento.MantenimientoResumenDTO;
import org.core.otass.application.dto.mantenimiento.MantenimientoResumenRequestDTO;
import org.core.otass.application.dto.mantenimiento.ProcesarMantenimientoRequestDTO;
import org.core.otass.application.dto.mantenimiento.ProgramacionResponseDTO;
import org.core.otass.application.dto.mantenimiento.RegistroMantenimientoRequestDTO;
import org.core.otass.application.dto.mantenimiento.ResultadoProcesamientoDTO;
import org.core.otass.application.dto.mantenimiento.TipoActividadDTO;
import org.core.otass.application.dto.mantenimiento.TipoActividadRequestDTO;
import org.core.otass.application.service.MantenimientoService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/mantenimiento")
@RequiredArgsConstructor
@Tag(name = "Mantenimiento", description = "Operaciones relacionadas a mantenimientos")
public class MantenimientoController {

    private final MantenimientoService mantenimientoService;

    @PostMapping("/listar")
    @Operation(summary = "Listar mantenimientos por EPS")
    public ResponseEntity<Map<String, Object>> obtenerResumenPorEps(@RequestBody MantenimientoResumenRequestDTO request) {
        Page<List<MantenimientoResumenDTO>> pagina = mantenimientoService.obtenerResumenPorEps(request);
        Map<String, Object> response = new HashMap<>();
        response.put("content", pagina.getContent()); // Lista de órdenes filtradas
        response.put("totalItems", pagina.getTotalElements()); // Total de elementos para frontend

        return ResponseEntity.ok(response);
    }

    @PostMapping("/actividad/tipos")
    @Operation(summary = "Listar tipos de actividad por EPS")
    public ResponseEntity<List<TipoActividadDTO>> listarTiposActividad(@RequestBody EpsIdRequestDTO request) {
        return ResponseEntity.ok(mantenimientoService.listarTiposActividad(request.getEpsId()));
    }

    @PostMapping("/actividad/tipos/descripciones")
    @Operation(summary = "Listar actividades por tipo de actividad")
    public ResponseEntity<List<ActividadDTO>> listarActividadesPorTipo(@RequestBody TipoActividadRequestDTO request) {
        return ResponseEntity.ok(mantenimientoService.listarActividadesPorTipo(request.getTipoActividadId()));
    }

    @PostMapping("/registrar")
    @Operation(summary = "Registrar un nuevo mantenimiento")
    public ResponseEntity<Map<String, String>> registrarMantenimiento(@RequestBody RegistroMantenimientoRequestDTO mantenimiento) {
        String numeroOrdenCreada = mantenimientoService.registrarMantenimiento(mantenimiento);
        Map<String, String> response = new HashMap<>();
        response.put("numeroOrden", numeroOrdenCreada);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/calendario/{epsId}")
    @Operation(summary = "Obtiene el calendario de mantenimiento por EPS")
    public ResponseEntity<List<ListarCalendarioMantenimientoDTO>> obtenerCalendarioMantenimiento(@PathVariable Integer epsId) {
        List<ListarCalendarioMantenimientoDTO> calendarioMantenimiento = mantenimientoService.listarCalendarioMantenimientoPorEps(epsId);
        return ResponseEntity.ok(calendarioMantenimiento);
    }

    @PostMapping("/listar/filtro")
    @Operation(summary = "Listar mantenimientos por filtros")
    public ResponseEntity<Map<String, Object>> obtenerResumenFiltroPorEps(@RequestBody MantenimientoResumenRequestDTO request) {
        Page<MantenimientoResumenDTO> pagina = mantenimientoService.obtenerResumenFiltroPorEps(request);

        Map<String, Object> response = new HashMap<>();
        response.put("content", pagina.getContent());
        response.put("totalItems", pagina.getTotalElements());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/detalle")
    @Operation(summary = "Obtener detalle de mantenimiento")
    public ResponseEntity<MantenimientoDetalleDTO> obtenerDetalle(@RequestBody MantenimientoDetalleRequestDTO request) {
        return ResponseEntity.ok(mantenimientoService.obtenerDetallePorId(request.mantenimientoId()));
    }

    @PostMapping("/editar")
    @Operation(summary = "Editar un mantenimiento existente")
    public ResponseEntity<Map<String, String>> editarMantenimiento(@RequestBody RegistroMantenimientoRequestDTO mantenimiento) {
        String numeroOrdenCreada = mantenimientoService.editarMantenimiento(mantenimiento);
        Map<String, String> response = new HashMap<>();
        response.put("numeroOrden", numeroOrdenCreada);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/exportar/excel")
    @Operation(summary = "Exportar mantenimientos a Excel")
    public ResponseEntity<List<ListarExcelMantenimientoDTO>> exportarMantenimientosAExcel(@RequestBody ListarExcelMantenimientoRequestDTO request) {
        List<ListarExcelMantenimientoDTO> mantenimientos = mantenimientoService.listarExcelMantenimientoPorEps(request  );
        return ResponseEntity.ok(mantenimientos);
    }

    @PostMapping("/procesar")
    @Operation(summary = "Procesar mantenimientos y generar órdenes de trabajo")
    public ResponseEntity<ResultadoProcesamientoDTO> procesarMantenimientos(
            @RequestBody ProcesarMantenimientoRequestDTO request) {

        ResultadoProcesamientoDTO resultado = mantenimientoService
            .procesarMantenimientos(request.getEpsId(), request.getFecha(), request.getUsuarioId());

        return ResponseEntity.ok(resultado);
    }


    @PostMapping("/programaciones/filtro")
    @Operation(summary = "Buscar programaciones por filtros")
    public ResponseEntity<List<ProgramacionResponseDTO>> obtenerProgramaciones(@RequestBody FiltroProgramacionRequestDTO filtro) {
        List<ProgramacionResponseDTO> resultados = mantenimientoService.obtenerProgramacionesPorFiltros(filtro);
        return ResponseEntity.ok(resultados);
    }

}
