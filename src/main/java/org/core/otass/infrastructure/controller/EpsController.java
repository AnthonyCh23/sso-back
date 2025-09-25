package org.core.otass.infrastructure.controller;

import org.core.otass.application.dto.EpsDTO;
import org.core.otass.application.dto.EpsRequestDTO;
import org.core.otass.application.service.EpsService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import lombok.RequiredArgsConstructor;

import java.util.List;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/eps")
@RequiredArgsConstructor
@Tag(name = "EPS Controller", description = "Gestión de Empresas Prestadoras de Salud")
public class EpsController {

    private final EpsService epsService;

    @PostMapping(value = "/registrarEmpresa", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Crear una nueva EPS", description = "Crea y guarda una nueva EPS con sus adjuntos")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<?> registrarEps(
        @RequestPart(value = "model") String model, 
        @RequestPart(value = "logo", required = false) MultipartFile logoFile,
        @RequestPart(value = "mini", required = false) MultipartFile miniFile,
        @RequestPart(value = "imagen", required = false) MultipartFile imagenFile
    ) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            EpsRequestDTO request = mapper.readValue(model, EpsRequestDTO.class);

            return ResponseEntity.ok(epsService.registrarEps(request, logoFile, miniFile, imagenFile));
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al intentar registrar la Eps");
        }
    }

    @GetMapping("/obtenerEps")
    @Operation(summary = "Obtener todas las EPS", description = "Retorna la lista de todas las EPS registradas en la BD")
    public ResponseEntity<?> obtenerEps() {
           List<EpsDTO> epsList = epsService.obtenerEps();
           return ResponseEntity.ok(epsList);
    }

    @GetMapping("/{codigo}")
    @Operation(summary = "Obtener EPS por código", description = "Retorna una EPS específica según su código")
    public ResponseEntity<?> obtenerPorCodigo(@PathVariable String codigo) {
        EpsDTO dto = epsService.buscarPorCodigo(codigo);
        return ResponseEntity.ok().body(dto); // HTTP 404 Not Found
    }
    
    @PostMapping("/obtenerEpsFiltro")
    @Operation(summary = "Obtener EPS", description = "Retorna las EPS paginadas")
    @ApiResponse(responseCode = "200", description = "Obtener lista de Eps")
    public ResponseEntity<?> obtenerListaEps(@RequestBody EpsRequestDTO request) {
        return ResponseEntity.ok(epsService.obtenerEpsFiltro(request));
    }

    @PostMapping("/modificarEps")
    @Operation(summary = "Obtener EPS", description = "Actualizar datos de la Eps")
    @ApiResponse(responseCode = "200", description = "Datos de la Eps actualizados correctamente")
    public ResponseEntity<?> actualizarDatosEps(
        @RequestPart(value = "model") String model,
        @RequestPart(value = "logo", required = false) MultipartFile logoFile,
        @RequestPart(value = "mini", required = false) MultipartFile miniFile,
        @RequestPart(value = "imagen", required = false) MultipartFile imagenFile
    ) {
        try {
            String nombreLogoAdjunto = "";
            String nombreMiniLogoAdjunto = "";
            String nombreImagenAdjunto = "";

            ObjectMapper mapper = new ObjectMapper();
            EpsRequestDTO request = mapper.readValue(model, EpsRequestDTO.class);

            if (logoFile != null) {
                nombreLogoAdjunto = epsService.guardarAdjuntosEps(logoFile, request.getId(), "Logo-");
            }
            if (miniFile != null) {
                nombreMiniLogoAdjunto = epsService.guardarAdjuntosEps(miniFile, request.getId(), "Mini-");
            }
            if (imagenFile != null) {
                nombreImagenAdjunto = epsService.guardarAdjuntosEps(imagenFile, request.getId(), "Imagen-");
            }

            request.setLogo(nombreLogoAdjunto);
            request.setLogoMini(nombreMiniLogoAdjunto);
            request.setImagen(nombreImagenAdjunto);

            return ResponseEntity.ok(epsService.actualizarDatosEps(request));
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al intentar actualizar la Eps");
        }
    }

    @PostMapping("/eliminarEmpresa")
    public ResponseEntity<?> eliminarEps(@RequestBody EpsRequestDTO request) {
        return ResponseEntity.ok(epsService.eliminarEps(request));
    }

    @GetMapping("/recuperarImagen")
    public ResponseEntity<?> recuperarImagenEps(@RequestParam String nombreAdjunto) {
        return ResponseEntity.ok(epsService.recuperarArchivoBase64(nombreAdjunto));
    }

    @PostMapping("/verificar-nombre")
    @Operation(summary = "Verificacion de empresa ya existente", description = "Este endpoint es verificar el nombre de la empresa")
    @ApiResponse(responseCode = "200", description = "Se verifico rol correctamente")
    public ResponseEntity<?> epsExiste(@RequestBody EpsRequestDTO request) {
        return ResponseEntity.ok(epsService.yaExistemaEpsConNombre(request));
    }
}
