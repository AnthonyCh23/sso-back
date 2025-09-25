package org.core.otass.application.service;

import java.time.LocalDateTime;
import java.util.List;

import org.core.otass.application.dto.UbicacionCuadrillaDTO;
import org.core.otass.application.dto.ubicacion.UbicacionesGpsRequestDTO;
import org.core.otass.domain.exception.UbicacionGpsException;
import org.core.otass.domain.repository.UbicacionGpsRepository;
import org.core.otass.infrastructure.persistence.entity.CuadrillaDispositivoEntity;
import org.core.otass.infrastructure.persistence.entity.UbicacionGpsEntity;
import org.core.otass.infrastructure.persistence.repository.JpaCuadrillaDispositivoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroEstadoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaUbicacionGpsRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UbicacionGpsService {

    private final UbicacionGpsRepository repository;
    private final JpaMaestroEstadoRepository jpaMaestroEstadoRepository;
    private final JpaUbicacionGpsRepository ubicacionGpsRepository;
    private final JpaCuadrillaDispositivoRepository jpaCuadrillaDispositivoRepository;

    public List<UbicacionCuadrillaDTO> obtenerUbicaciones(Integer epsId) {
        return repository.obtenerUbicacionCuadrillaPorEpsId(epsId).stream()
            .map(proj -> {
                UbicacionCuadrillaDTO dto = new UbicacionCuadrillaDTO();
                dto.setCuadrillaId(proj.getCuadrillaId());
                dto.setLatitud(proj.getLatitud());
                dto.setLongitud(proj.getLongitud());
                dto.setIcono(proj.getIcono());
                dto.setColor(proj.getColor());
                dto.setNombreCuadrilla(proj.getNombreCuadrilla());
                dto.setNumeroOrden(proj.getNumeroOrden());
                dto.setEstadoOrden(jpaMaestroEstadoRepository.obtenerNombreEstadoPorId(proj.getEstadoOrden()));
                dto.setCantidadOrdenes(proj.getCantidadOrdenes());
                dto.setCodigoColorOrdenes(proj.getCodigoColorOrdenes());
                return dto;
            }).toList();
    }

    public UbicacionCuadrillaDTO obtenerUbicacion(Integer epsId, Integer cuadrillaId) {
        var proj = repository.obtenerUbicacionCuadrillaPorEpsIdYCuadrilla(epsId, cuadrillaId);
        if (proj == null) return null;

        UbicacionCuadrillaDTO dto = new UbicacionCuadrillaDTO();
        dto.setCuadrillaId(proj.getCuadrillaId());
        dto.setLatitud(proj.getLatitud());
        dto.setLongitud(proj.getLongitud());
        
        return dto;
    }

    public void registrarUbicaciones(UbicacionesGpsRequestDTO request) {
        CuadrillaDispositivoEntity cuadrillaDispositivoEntity = jpaCuadrillaDispositivoRepository
                .findByCuadrilla_Id(request.getCuadrillaId())
                .orElseThrow(() -> new UbicacionGpsException("Cuadrilla no encontrada con ID: " + request.getCuadrillaId()));

        request.getUbicaciones().forEach(ubicacionDTO -> {
            UbicacionGpsEntity entity = new UbicacionGpsEntity();
            entity.setDispositivo(cuadrillaDispositivoEntity.getDispositivo());
            entity.setLatitud(ubicacionDTO.getLatitud());
            entity.setLongitud(ubicacionDTO.getLongitud());
            entity.setVelocidad(ubicacionDTO.getVelocidad());
            entity.setFechaCreacion(LocalDateTime.now());
            ubicacionGpsRepository.save(entity);
        });
    }

}
