package org.core.otass.infrastructure.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.core.otass.application.dto.MessageDTO;
import org.core.otass.application.dto.materiales.MaterialDTO;
import org.core.otass.application.dto.materiales.MaterialRequestDTO;
import org.core.otass.application.dto.materiales.MaterialResponseDTO;
import org.core.otass.application.dto.materiales.MaterialTempDTO;
import org.core.otass.application.dto.materiales.MaterialTempResponseDTO;
import org.core.otass.application.dto.materiales.UltimoMovimientoDTO;
import org.core.otass.application.service.MaterialService;
import org.core.otass.application.util.Constantes;
import org.core.otass.infrastructure.config.security.JwtUsuario;
import org.core.otass.infrastructure.persistence.entity.SincronizacionEntity;
import org.core.otass.infrastructure.persistence.repository.JpaSincronizacionRepository;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/materiales")
@RequiredArgsConstructor
@Tag(name = "Materiales", description = "Operaciones relacionadas a materiales")
public class MaterialController {

    private final MaterialService materialService;
    private final JpaSincronizacionRepository sincronizacionRepository;

    @PostMapping("/sincronizar")
    @Operation(summary = "Iniciar la sincronización de materiales")
    public ResponseEntity<MessageDTO> iniciarSincronizacion(@AuthenticationPrincipal JwtUsuario usuario) {
        materialService.iniciarSincronizacion(usuario.getIdUsuario());
        return ResponseEntity.accepted()
                .body(new MessageDTO("Sincronización iniciada."));
    }

    @GetMapping("/sincronizar/estado")
    @Operation(summary = "Obtener el estado del último proceso de sincronización")
    public ResponseEntity<SincronizacionEntity> obtenerEstado(@AuthenticationPrincipal JwtUsuario usuario) {
        return sincronizacionRepository.findTopByUsuarioIdOrderByFechaInicioDesc(usuario.getIdUsuario())
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    @Operation(summary = "Listar todos los materiales sincronizados")
    public ResponseEntity<Map<String, Object>> listar(
            @RequestParam(defaultValue = "1") Integer pagina,
            @RequestParam(defaultValue = "10") Integer tamanioPagina) {
        Page<MaterialTempDTO> paginaMateriales = materialService.listarMateriales(pagina, tamanioPagina);
        Map<String, Object> response = new HashMap<>();
        response.put("datos", paginaMateriales.getContent());

        Map<String, Object> paginacion = new HashMap<>();
        paginacion.put(Constantes.PAGINA_ACTUAL, paginaMateriales.getNumber() + 1);
        paginacion.put(Constantes.POR_PAGINA, paginaMateriales.getSize());
        paginacion.put(Constantes.TOTAL_ITEMS, paginaMateriales.getTotalElements());
        paginacion.put("total_paginas", paginaMateriales.getTotalPages());
        paginacion.put(Constantes.TIENE_PAGINA_SIGUIENTE, paginaMateriales.hasNext());
        paginacion.put(Constantes.TIENE_PAGINA_ANTERIOR, paginaMateriales.hasPrevious());

        response.put(Constantes.PAGINACION, paginacion);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/buscar")
    @Operation(summary = "Buscar materiales sincronizados por código")
    public ResponseEntity<List<MaterialTempResponseDTO>> searchByCodigo(
            @RequestParam String codigo) {
        return ResponseEntity.ok(materialService.searchByCodigo(codigo));
    }

    @PostMapping
    @Operation(summary = "Registrar un nuevo material")
    public ResponseEntity<MaterialResponseDTO> registrar(@RequestBody MaterialRequestDTO dto) {
        MaterialResponseDTO material = materialService.registrar(dto);
        return ResponseEntity.ok(material);
    }

    @GetMapping("/ultimos-movimientos")
    @Operation(summary = "Obtener últimos movimientos de un material por nombre")
    public List<UltimoMovimientoDTO> getUltimosMovimientos(
            @RequestParam Integer epsId,
            @RequestParam Integer almacenId,
            @RequestParam String nombre
    ) {
        return materialService.obtenerUltimosMovimientos(epsId, almacenId, nombre);
    }

    @GetMapping("/eps/{epsId}")
    @Operation(summary = "Listar materiales activos por EPS")
    public ResponseEntity<Map<String, Object>> listarPorEpsActivos(@PathVariable Integer epsId,
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) String tipoMaterial,
            @RequestParam(required = false) Boolean activo,
            @RequestParam(defaultValue = "1") Integer pagina,
            @RequestParam(defaultValue = "10") Integer tamanioPagina) {
        Page<MaterialDTO> paginaMateriales = materialService.listarPorEpsActivos(epsId, codigo, tipoMaterial, activo, pagina, tamanioPagina);
        Map<String, Object> response = new HashMap<>();
        response.put("datos", paginaMateriales.getContent());

        Map<String, Object> paginacion = new HashMap<>();
        paginacion.put(Constantes.PAGINA_ACTUAL, paginaMateriales.getNumber() + 1);
        paginacion.put(Constantes.POR_PAGINA, paginaMateriales.getSize());
        paginacion.put(Constantes.TOTAL_ITEMS, paginaMateriales.getTotalElements());
        paginacion.put("total_paginas", paginaMateriales.getTotalPages());
        paginacion.put(Constantes.TIENE_PAGINA_SIGUIENTE, paginaMateriales.hasNext());
        paginacion.put(Constantes.TIENE_PAGINA_ANTERIOR, paginaMateriales.hasPrevious());

        response.put(Constantes.PAGINACION, paginacion);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/eps/{epsId}/codigo/{codigo}")
    @Operation(summary = "Obtener material por código y EPS")
    public ResponseEntity<MaterialDTO> obtenerPorCodigoYEps(@PathVariable Integer epsId, @PathVariable String codigo) {
        MaterialDTO material = materialService.buscarPorCodigoYEps(codigo, epsId);
        return ResponseEntity.ok(material);
    }

    @GetMapping("/eps/{epsId}/buscar")
    @Operation(summary = "Buscar materiales por código parcial y EPS")
    public ResponseEntity<List<MaterialDTO>> buscarPorCodigoParcialYEps(
            @PathVariable Integer epsId,
            @RequestParam String codigo,
            @RequestParam(required = false) Integer familia) {
        List<MaterialDTO> materiales = materialService.buscarPorCodigoParcialYEps(codigo, epsId, familia);
        return ResponseEntity.ok(materiales);
    }

    @PostMapping("/editar")
    @Operation(summary = "Editar un material existente")
    public ResponseEntity<MaterialResponseDTO> editar(@RequestBody MaterialRequestDTO dto) {
        MaterialResponseDTO material = materialService.editar(dto);
        return ResponseEntity.ok(material);
    }

    @GetMapping("/eps/{epsId}/buscar-nombre")
    @Operation(summary = "Buscar materiales por nombre parcial y EPS")
    public ResponseEntity<List<MaterialResponseDTO>> buscarPorNombreYEps(
            @PathVariable Integer epsId,
            @RequestParam String nombre,
            @RequestParam(required = false) Integer familia) {
        List<MaterialResponseDTO> materiales = materialService.buscarPorNombreYEps(nombre, epsId, familia);
        return ResponseEntity.ok(materiales);
    }

}
