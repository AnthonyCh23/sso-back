package org.core.otass.infrastructure.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.core.otass.application.dto.CatastroActivoDTO;
import org.core.otass.application.service.CatastroService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Catastro", description = "Operaciones para consulta de activos de catastro")
@RestController
@RequestMapping("/api/catastro")
public class CatastroController {

    private final CatastroService catastroService;

    public CatastroController(CatastroService catastroService) {
        this.catastroService = catastroService;
    }

    @Operation(
        summary = "Listar todos los activos de catastro",
        description = "Devuelve la lista completa de activos obtenidos de la API externa."
    )
    @ApiResponse(responseCode = "200", description = "Lista de activos obtenida correctamente")
    @GetMapping("/activos")
    public ResponseEntity<List<CatastroActivoDTO>> listarActivos() {
        List<CatastroActivoDTO> activos = catastroService.listarActivos();
        return ResponseEntity.ok(activos);
    }

    @Operation(
        summary = "Listar tipos únicos de activos",
        description = "Devuelve una lista de los tipos de activos (accesorios) únicos."
    )
    @ApiResponse(responseCode = "200", description = "Lista de tipos de activos obtenida correctamente")
    @GetMapping("/tipos-activo")
    public ResponseEntity<List<String>> listarTiposActivo() {
        return ResponseEntity.ok(catastroService.listarTiposActivos());
    }

    @Operation(
        summary = "Listar códigos de activos por tipo",
        description = "Devuelve una lista de códigos de activos filtrados por tipo y por texto opcional (autocompletado)."
    )
    @ApiResponse(responseCode = "200", description = "Lista de códigos obtenida correctamente")
    @GetMapping("/codigos")
    public ResponseEntity<List<String>> listarCodigosPorTipo(
            @Parameter(description = "Tipo de activo (accesorio)", required = true)
            @RequestParam String tipo,
            @Parameter(description = "Texto para autocompletar el código", required = false)
            @RequestParam(required = false) String query) {
        return ResponseEntity.ok(catastroService.listarCodigosPorTipo(tipo, query));
    }

    @Operation(
        summary = "Obtener datos de un activo por código",
        description = "Devuelve todos los datos de un activo específico según su código."
    )
    @ApiResponse(responseCode = "200", description = "Activo encontrado")
    @ApiResponse(responseCode = "404", description = "Activo no encontrado")
    @GetMapping("/accesorio")
    public ResponseEntity<CatastroActivoDTO> obtenerPorCodigo(
            @Parameter(description = "Código del activo", required = true)
            @RequestParam String codigo) {
        CatastroActivoDTO dto = catastroService.obtenerPorCodigo(codigo);
        if (dto != null) {
            return ResponseEntity.ok(dto);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
