package org.core.otass.application.service;

import java.time.LocalDateTime;
import java.util.List;

import org.core.otass.application.dto.dispositivo.DispositivoMovilEditarRequestDTO;
import org.core.otass.application.dto.dispositivo.DispositivoMovilRequestDTO;
import org.core.otass.application.dto.dispositivo.DispositivoMovilResponseDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.domain.exception.DispositivoMovilException;
import org.core.otass.infrastructure.persistence.entity.DispositivoMovilEntity;
import org.core.otass.infrastructure.persistence.entity.EpsEntity;
import org.core.otass.infrastructure.persistence.entity.MaestroEstadoEntity;
import org.core.otass.infrastructure.persistence.repository.JpaDispositivoMovilRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DispositivoMovilService {

    private final JpaDispositivoMovilRepository repository;

    public DispositivoMovilResponseDTO registrar(DispositivoMovilRequestDTO request) {
        // Validar existencia de IMEI
        if (request.getImei() != null && repository.existsByImeiAndEsEliminadoFalse(request.getImei())) {
            throw new DispositivoMovilException("El IMEI ya está registrado: " + request.getImei());
        }
        var domain = this.toDomain(request);
        var guardado = repository.save(domain);
        return this.toResponseDTO(guardado);
    }

    public List<DispositivoMovilResponseDTO> listar(Integer epsId) {
        return repository.findByEps_IdAndEsEliminadoFalseAndEstado_Nombre(epsId, Constantes.ESTADO_ACTIVADO)
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public DispositivoMovilResponseDTO editar(DispositivoMovilEditarRequestDTO request) {
        DispositivoMovilEntity entity = repository.findByIdAndEsEliminadoFalse(request.getId())
                .orElseThrow(() -> new DispositivoMovilException("Dispositivo no encontrado con ID: " + request.getId()));

        // Validar si otro dispositivo tiene el mismo IMEI
        if (request.getImei() != null) {
            boolean imeiDuplicado = repository.existsByImeiAndEsEliminadoFalseAndIdNot(request.getImei(), request.getId());
            if (imeiDuplicado) {
                throw new DispositivoMovilException("El IMEI ya está registrado en otro dispositivo: " + request.getImei());
            }
        }

        entity.setNombre(request.getNombre());
        entity.setImei(request.getImei());
        entity.setNumeroTelefono(request.getNumeroTelefono());
        entity.setModelo(request.getModelo());
        entity.setSistemaOperativo(request.getSistemaOperativo());
        entity.setVersionApp(request.getVersionApp());
        entity.setFechaModificacion(LocalDateTime.now());

        DispositivoMovilEntity actualizado = repository.save(entity);
        return this.toResponseDTO(actualizado);
    }

    public void eliminar(Integer id) {
        DispositivoMovilEntity entity = repository.findByIdAndEsEliminadoFalse(id)
                .orElseThrow(() -> new IllegalArgumentException("Dispositivo no encontrado con ID: " + id));
        
        entity.setEsEliminado(true);
        entity.setFechaModificacion(LocalDateTime.now());

        repository.save(entity);
    }

    public DispositivoMovilEntity toDomain(DispositivoMovilRequestDTO dto) {
        DispositivoMovilEntity entity = new DispositivoMovilEntity();
        entity.setEps(dto.getEpsId() != null ? new EpsEntity(dto.getEpsId()) : null);
        entity.setNombre(dto.getNombre());
        entity.setImei(dto.getImei());
        entity.setNumeroTelefono(dto.getNumeroTelefono());
        entity.setModelo(dto.getModelo());
        entity.setSistemaOperativo(dto.getSistemaOperativo());
        entity.setVersionApp(dto.getVersionApp());
        Integer estadoId = this.obtenerEstadoDispositivoMovil(dto.getEpsId());
        entity.setEstado(!estadoId.equals(0) ? new MaestroEstadoEntity(estadoId) : null);
        entity.setEsEliminado(false);
        entity.setFechaCreacion(LocalDateTime.now());
        return entity;
    }

    public DispositivoMovilResponseDTO toResponseDTO(DispositivoMovilEntity entity) {
        DispositivoMovilResponseDTO dto = new DispositivoMovilResponseDTO();
        dto.setId(entity.getId());
        dto.setNombre(entity.getNombre());
        dto.setImei(entity.getImei());
        dto.setModelo(entity.getModelo());
        dto.setSistemaOperativo(entity.getSistemaOperativo());
        dto.setNumeroTelefono(entity.getNumeroTelefono());
        return dto;
    }

    public Integer obtenerEstadoDispositivoMovil(Integer epsId) {
        if (Constantes.ID_EPS_SEDAPAR.equals(epsId)) {
            return Constantes.ID_ESTADO_ACTIVADO_SEDAPAR;
        } else if (Constantes.ID_EPS_ALN.equals(epsId)) {
            return Constantes.ID_ESTADO_ACTIVADO_ALN;
        } else {
            return 0;
        }
    }
}
