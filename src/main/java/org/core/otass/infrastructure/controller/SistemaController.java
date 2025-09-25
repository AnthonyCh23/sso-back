package org.core.otass.infrastructure.controller;

import java.util.Map;
import org.core.otass.application.dto.SistemaListadoDTO;
import org.core.otass.application.dto.SistemaRegistrarDTO;
import org.core.otass.application.dto.SistemasEliminarDTO;
import org.core.otass.application.service.SistemaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/sistema")
@RequiredArgsConstructor
@Tag(name = "Sistema", description = "Operaciones realizadas con los sistemas")
public class SistemaController {

    private final SistemaService sistemaService;

    @GetMapping("/listar-sistemas")
    public ResponseEntity<?> listarSistemas(@RequestParam Integer epsId) {
        return ResponseEntity.ok(sistemaService.listarSistemas(epsId));
    }

    @GetMapping("/listar-sistemas-por-usuario")
    @Operation(summary = "Obtener todos los sistemas por empresa", description = "Retorna la lista de todos los sistemas por empresa")
    public ResponseEntity<?> listarSistemasPorUsuario(@RequestParam Integer epsId, @RequestParam Integer usuarioId) {
        return ResponseEntity.ok(sistemaService.listarSistemasPorUsuario(epsId, usuarioId));
    }

    @GetMapping("/obtener-sistemas-paginado")
    @Operation(summary = "Obtener todos los sistemas", description = "Retorna la lista de todos los sistemas")
    public ResponseEntity<?> obtenerSistemasPaginado(
        @RequestParam String nombre,
        @RequestParam String descripcion,
        @RequestParam String estado,
        @RequestParam Integer paginaActual, 
        @RequestParam Integer itemsPosPagina
    ) {
        return ResponseEntity.ok(sistemaService.obtenerSistemasPaginado(
            nombre,
            descripcion,
            estado,
            paginaActual, 
            itemsPosPagina
        ));
    }

    @GetMapping("/obtener-sistemas")
    @Operation(summary = "Obtener todos los sistemas", description = "Retorna la lista de todos los sistemas")
    public ResponseEntity<?> obtenerSistemasSinPaginar() {
        return ResponseEntity.ok(sistemaService.obtenerSistemasSinPaginar());
    }

    @PostMapping("/eliminar-sistema")
    @Operation(summary = "Eliminar Sistema", description = "Este endpoint es para eliminar los sistemas")
    @ApiResponse(responseCode = "200", description = "Se elimino correctamente los sistemas")
    public ResponseEntity<?> eliminarRol(@RequestBody SistemasEliminarDTO request) {
        return ResponseEntity.ok(sistemaService.eliminarSistema(request));
    }

    @PostMapping("/registrar")
    @Operation(summary = "Registrar Sistema", description = "Este endpoint es para registrar los sistemas")
    @ApiResponse(responseCode = "200", description = "Se registro correctamente los sistemas")
    public ResponseEntity<?> registrarSistema(
        @RequestPart(value = "model") String model,
        @RequestPart(value = "logo") MultipartFile logo
    ) {
        try {
            String nombreLogo = "";
            ObjectMapper mapper = new ObjectMapper();

            SistemaRegistrarDTO request = mapper.readValue(model, SistemaRegistrarDTO.class);

            if (logo != null) {
                nombreLogo = sistemaService.guardarImagen(logo);
            }

            request.setLogo(nombreLogo);
            SistemaListadoDTO sistemaGuardado = sistemaService.registrarSistema(request);

            return ResponseEntity.ok(sistemaGuardado);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error registrando el sistema");
        }
    }

    @PostMapping("/editar")
    @Operation(summary = "Editar Sistema", description = "Este endpoint es para editar los sistemas")
    @ApiResponse(responseCode = "200", description = "Se edito correctamente los sistemas")
    public ResponseEntity<?> editarSistema(
            @RequestPart(value = "model") String model,
            @RequestPart(value = "logo") MultipartFile logo) {
        try {
            String nombreLogo = "";
            ObjectMapper mapper = new ObjectMapper();

            SistemaRegistrarDTO request = mapper.readValue(model, SistemaRegistrarDTO.class);

            if (logo != null) {
                nombreLogo = sistemaService.guardarImagen(logo);

            }

            request.setLogo(nombreLogo);

            Integer editados = sistemaService.editarSistema(request);

            return ResponseEntity.ok(Map.of(
                    "editados", editados));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error registrando el sistema");
        }

    }

    @GetMapping("/download")
    public ResponseEntity<?> descargarImagen(@RequestParam String fileName) {
        try {
            return ResponseEntity.ok(sistemaService.recuperarArchivoBase64(fileName));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/verificar-nombre")
    @Operation(summary = "Verificacion de empresa ya existente", description = "Este endpoint es verificar el nombre de la empresa")
    @ApiResponse(responseCode = "200", description = "Se verifico rol correctamente")
    public ResponseEntity<?> sistemaExiste(@RequestBody SistemaRegistrarDTO request) {
        return ResponseEntity.ok(sistemaService.yaExisteSistemaConNombre(request));
    }
}
