package org.core.otass.application.service;

import java.util.List;

import org.core.otass.application.dto.ActualizarGeoreferenciacionDTO;
import org.core.otass.application.dto.GeoreferenciacionDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.application.util.LogAuditoriaJson;
import org.core.otass.infrastructure.persistence.entity.OrdenTrabajoEntity;
import org.core.otass.infrastructure.persistence.repository.JpaOrdenTrabajoGeoreferenciacionRepository;
import org.core.otass.infrastructure.persistence.repository.JpaOrdenTrabajoRepository;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrdenTrabajoGeoreferenciacionService {

    private final JpaOrdenTrabajoGeoreferenciacionRepository repository;
    private final LogAuditoriaAccionesService logAuditoriaAccionesService;
    private final JpaOrdenTrabajoRepository jpaOrdenTrabajoRepository;

    public String actualizarGeoreferenciacion(Integer id, String codModulo, ActualizarGeoreferenciacionDTO dto) {

        OrdenTrabajoEntity orden = jpaOrdenTrabajoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Orden de trabajo no encontrada"));

        List<String> camposAnteriores = List.of("latitud", "longitud", "ubicacionReferencia", "referencia",
                "datosComplementariosDireccion");
        String valoresAnteriores = LogAuditoriaJson.extraerCamposComoJson(orden, camposAnteriores);
        List<String> camposNuevos = List.of("nLatitud", "nLongitud", "gUbicacionReferencia", "cReferencia",
                "cDatosComplementariosDireccion");
        String valoresNuevos = LogAuditoriaJson.extraerCamposComoJson(dto, camposNuevos);
        repository.actualizarGeoreferenciacion(
                id,
                dto.nLatitud(),
                dto.nLongitud(),
                dto.gUbicacionReferencia(),
                dto.cReferencia(),
                dto.cDatosComplementariosDireccion());

        logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(
                codModulo,
                Constantes.ACCION_ACTUALIZACION,
                "Actualización de georreferenciación de orden Nro: " + orden.getNumeroOrden(),
                "", valoresNuevos,
                valoresAnteriores);

        return "Georreferenciación actualizada correctamente.";
    }

    public GeoreferenciacionDTO obtenerGeoreferenciacion(Integer id) {
        return repository.obtenerGeoreferenciacionPorId(id);
    }
}