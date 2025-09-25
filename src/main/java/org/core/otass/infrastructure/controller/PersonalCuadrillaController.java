package org.core.otass.infrastructure.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.core.otass.application.dto.HistorialCuadrillaConsultaRequestDTO;
import org.core.otass.application.dto.HistorialCuadrillaResponseDTO;
import org.core.otass.application.dto.PersonalCuadrillaRequestDTO;
import org.core.otass.application.dto.PersonalResponseDTO;
import org.core.otass.application.service.CuadrillaOrdenService;
import org.core.otass.application.service.PersonalCuadrillaService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/personal-cuadrilla")
@Tag(name = "Personal Cuadrilla", description = "Operaciones relacionadas al personal de cuadrilla")
public class PersonalCuadrillaController {

    private final PersonalCuadrillaService personalCuadrillaService;
    private final CuadrillaOrdenService cuadrillaService;


    @PostMapping("/consulta")
    @Operation(summary = "Consulta de personal de cuadrilla")
    public List<PersonalResponseDTO> consultarPersonalCuadrilla(@RequestBody PersonalCuadrillaRequestDTO request) {
        return personalCuadrillaService.consultarPersonal(request.getEsResponsable(), request.getEpsId());
    }

    @PostMapping("/consultaHistorial")
    @Operation(summary = "Obtener historial cuadrilla por ID", description = "Este endpoint permite obtener la información del historial de una cuadrilla por su ID.")
    public ResponseEntity<?> obtenerHistorialCuadrillaPorId(@RequestBody HistorialCuadrillaConsultaRequestDTO request) {
        Page<HistorialCuadrillaResponseDTO> pagina = cuadrillaService.obtenerHistorialCuadrillaPorId(request.getIdCuadrilla(), request.getIdEps(), request.getFechaDesde(), request.getFechaHasta(),request.getPagina(), request.getTamanioPagina());
        
         Map<String, Object> response = new HashMap<>();
        response.put("response", pagina.getContent());        // lista de órdenes
        response.put("totalItems", pagina.getTotalElements()); // total de registros
        return ResponseEntity.ok(response);
    }

}

