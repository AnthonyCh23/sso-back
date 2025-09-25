package org.core.otass.infrastructure.controller;

import java.util.List;

import org.core.otass.application.dto.BuscarCuadrillaRequestDTO;
import org.core.otass.application.dto.CuadrillaConsultaRequestDTO;

import org.core.otass.application.dto.CuadrillaNombreResponseDTO;
import org.core.otass.application.dto.CuadrillaOrdenDTO;
import org.core.otass.application.dto.CuadrillaRequestDTO;
import org.core.otass.application.dto.CuadrillaResponseDTO;
import org.core.otass.application.dto.EliminarCuadrillaRequestDTO;
import org.core.otass.application.dto.ListadoNombreCuadrillaDTO;
import org.core.otass.application.dto.MessageDTO;
import org.core.otass.application.dto.cuadrilla.CuadrillaPlacarequestDTO;
import org.core.otass.application.dto.cuadrilla.CuadrillaResumenDTO;
import org.core.otass.application.service.CuadrillaOrdenService;
import org.core.otass.infrastructure.persistence.entity.CuadrillaOrdenEntity;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cuadrilla-orden")
@Tag(name = "CuadrillaOrden", description = "Operaciones relacionadas con la cuadrilla y orden de trabajo") 
public class CuadrillaOrdenController {

    private final CuadrillaOrdenService service;

    @GetMapping("/{idCuadrilla}")
    @Operation(summary = "Obtener datos de la cuadrilla", description = "Este endpoint permite obtener la información de una cuadrilla el ID de la cuadrilla.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cuadrilla obtenida correctamente"),
        @ApiResponse(responseCode = "404", description = "Cuadrilla no encontrada", content = @Content),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    public ResponseEntity<CuadrillaOrdenDTO> obtenerFiltradoCuadrillaOrden(@PathVariable Integer idCuadrilla) {
        CuadrillaOrdenDTO cuadrillaOrdenDTO = service.obtenerFiltradoCuadrillaOrden(idCuadrilla);
        return ResponseEntity.ok(cuadrillaOrdenDTO);
    }

    @PostMapping
    @Operation(summary = "Registro de cuadrillas", description = "Este endpoint permite registrar una nueva cuadrilla.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cuadrilla registrada correctamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    public ResponseEntity<MessageDTO> registrar(@RequestBody CuadrillaRequestDTO dto) {
        service.registrarCuadrilla(dto);
        return ResponseEntity.ok(new MessageDTO("El registro de la cuadrilla fue realizado con éxito."));
    }

    @PostMapping("/consulta")
    @Operation(summary = "Obtener cuadrilla por ID y EPS", description = "Este endpoint permite obtener la información de una cuadrilla por su ID y el ID de la EPS.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cuadrilla obtenida correctamente"),
        @ApiResponse(responseCode = "404", description = "Cuadrilla no encontrada", content = @Content),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    public ResponseEntity<CuadrillaResponseDTO> obtenerPorIdYPorEps(@RequestBody CuadrillaConsultaRequestDTO request) {
        CuadrillaResponseDTO response = service.obtenerCuadrillaPorId(request.getIdCuadrilla(), request.getEpsId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/editar")
    @Operation(summary = "Editar cuadrilla", description = "Este endpoint permite editar la información de una cuadrilla.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cuadrilla editada correctamente"),
        @ApiResponse(responseCode = "404", description = "Cuadrilla no encontrada", content = @Content),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    public ResponseEntity<MessageDTO> editar(@RequestBody CuadrillaRequestDTO dto) {
        service.editarCuadrilla(dto);
        return ResponseEntity.ok(new MessageDTO("El registro de la cuadrilla fue editado con éxito."));
    }

    @PostMapping(value = "/registro", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Registrar cuadrilla con adjuntos", description = "Este endpoint permite registrar una nueva cuadrilla junto con sus adjuntos.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cuadrilla registrada correctamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    public ResponseEntity<MessageDTO> registrarConAdjuntos(
            @RequestPart("cuadrilla") String dtoString,
            @RequestPart(value = "imagenes", required = false) List<MultipartFile> imagenes) {

        log.info("JSON recibido como String: {}", dtoString);

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            CuadrillaRequestDTO dto = objectMapper.readValue(dtoString, CuadrillaRequestDTO.class);
    
            CuadrillaOrdenEntity cuadrillaEntity = service.registrarCuadrilla(dto);
            log.info("Guardando adjuntos para cuadrillaId: {}", cuadrillaEntity.getId());
    
            if (imagenes != null && !imagenes.isEmpty()) {
                log.info("Cantidad de imágenes recibidas: {}", imagenes.size());
                service.guardarAdjuntos(imagenes, cuadrillaEntity);
            } else {
                log.info("No se recibieron imágenes.");
            }
    
            return ResponseEntity.ok(new MessageDTO("Registro completo realizado con éxito."));
        } catch (Exception e) {
            log.error("Error al parsear cuadrilla JSON: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(new MessageDTO("Error al procesar el JSON de cuadrilla."));
        }
    }

    @PostMapping(value = "/modificar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Editar cuadrilla con adjuntos", description = "Este endpoint permite editar una cuadrilla junto con sus adjuntos.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cuadrilla registrada correctamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    public ResponseEntity<MessageDTO> editarConAdjuntos(
            @RequestPart("cuadrilla") String dtoString,
            @RequestPart(value = "imagenes", required = false) List<MultipartFile> imagenes) {

        log.info("JSON recibido como String: {}", dtoString);

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            CuadrillaRequestDTO dto = objectMapper.readValue(dtoString, CuadrillaRequestDTO.class);
    
            CuadrillaOrdenEntity cuadrillaEntity = service.editarCuadrilla(dto);
            log.info("Guardando adjuntos para cuadrillaId: {}", cuadrillaEntity.getId());
    
            if (imagenes != null && !imagenes.isEmpty()) {
                log.info("Cantidad de imágenes recibidas: {}", imagenes.size());
                service.eliminarAdjuntosPorIdCuadrilla(cuadrillaEntity.getId());
                service.guardarAdjuntos(imagenes, cuadrillaEntity);
            } else {
                log.info("No se recibieron imágenes.");
            }
    
            return ResponseEntity.ok(new MessageDTO("El registro de la cuadrilla fue editado con éxito."));
        } catch (Exception e) {
            log.error("Error al parsear cuadrilla JSON: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(new MessageDTO("Error al procesar el JSON de cuadrilla."));
        }
    }

    @DeleteMapping("/cuadrilla")
    @Operation(summary = "Eliminar cuadrilla", description = "Este endpoint permite eliminar una cuadrilla de forma lógica.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cuadrilla eliminada correctamente"),
        @ApiResponse(responseCode = "404", description = "Cuadrilla no encontrada", content = @Content),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    public ResponseEntity<MessageDTO> eliminarCuadrilla(@RequestBody EliminarCuadrillaRequestDTO request) {
        service.eliminarCuadrilla(
            request.getCuadrillaId(),
            request.getEpsId(),
            request.getUsuarioModificaId()
        );
        return ResponseEntity.ok(new MessageDTO("Cuadrilla eliminada con éxito."));
    }

    @PostMapping("/cuadrilla/buscar")
    @Operation(summary = "Buscar cuadrilla por nombre y EPS", description = "Este endpoint permite buscar una cuadrilla por su nombre y el ID de la EPS.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cuadrilla encontrada correctamente"),
        @ApiResponse(responseCode = "404", description = "Cuadrilla no encontrada", content = @Content),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    public ResponseEntity<CuadrillaNombreResponseDTO> buscarPorNombreYEps(
            @RequestBody BuscarCuadrillaRequestDTO request) {
                CuadrillaNombreResponseDTO resultado = service.buscarPorNombreYEps(
            request.getNombreCuadrilla(), request.getEpsId());

        return ResponseEntity.ok(resultado);
    }

    @PostMapping("/lista/nombres")
    @Operation(summary = "Listar nombres de cuadrillas por EPS", description = "Este endpoint permite listar todas los nombres de las cuadrillas de una EPS.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Listado de cuadrillas obtenido correctamente"),
        @ApiResponse(responseCode = "404", description = "Cuadrillas no encontradas", content = @Content),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    public ResponseEntity<List<ListadoNombreCuadrillaDTO>> listarCuadrillasPorEps(@RequestBody CuadrillaConsultaRequestDTO request) {
        List<ListadoNombreCuadrillaDTO> listadoNombreCuadrillas = service.listarCuadrillasPorEps(request.getEpsId());
        return ResponseEntity.ok(listadoNombreCuadrillas);
    }

    @PostMapping("/buscar-por-correo")
    @Operation(summary = "Buscar cuadrilla por correo del encargado y EPS", description = "Este endpoint permite buscar una cuadrilla por el correo del encargado y el ID de la EPS.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cuadrilla encontrada correctamente"),
        @ApiResponse(responseCode = "404", description = "Cuadrilla no encontrada", content = @Content),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    public ResponseEntity<CuadrillaOrdenDTO> buscarPorCorreo(@RequestBody BuscarCuadrillaRequestDTO request) {
        CuadrillaOrdenDTO dto = service.obtenerCuadrillaPorCorreoYeps(
            request.getCorreoEncargado(),
            request.getEpsId()
        );
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/listar-por-movilidad")
    @Operation(summary = "Listar cuadrillas por tipo de movilidad y placa", description = "Este endpoint permite listar las cuadrillas según el tipo de movilidad y la placa del vehículo.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cuadrillas obtenidas correctamente"),
        @ApiResponse(responseCode = "404", description = "Cuadrillas no encontradas", content = @Content),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content)
    })
    public ResponseEntity<List<CuadrillaResumenDTO>> listarResumen(@RequestBody CuadrillaPlacarequestDTO filtro) {
        List<CuadrillaResumenDTO> resultado = service.obtenerCuadrillasPorTipoMovilidadYPlaca(filtro);
        return ResponseEntity.ok(resultado);
    }

}
