package org.core.otass.application.service;
import java.time.LocalDateTime;
import java.util.List;

import org.core.otass.application.dto.almacen.AlmacenDTO;
import org.core.otass.application.dto.almacen.AlmacenRequestDTO;
import org.core.otass.application.dto.almacen.AlmacenResponseDTO;
import org.core.otass.application.dto.almacen.AlmacenSelectorDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.application.util.LogAuditoriaJson;
import org.core.otass.domain.exception.AlmacenException;
import org.core.otass.infrastructure.persistence.entity.AlmacenEntity;
import org.core.otass.infrastructure.persistence.entity.EpsEntity;
import org.core.otass.infrastructure.persistence.entity.PersonalEntity;
import org.core.otass.infrastructure.persistence.repository.JpaAlmacenRepository;
import org.core.otass.infrastructure.persistence.repository.JpaEpsRepository;
import org.core.otass.infrastructure.persistence.repository.JpaPersonalRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AlmacenService {

    private final JpaAlmacenRepository repository;
    private final JpaEpsRepository jpaEpsRepository;
    private final LogAuditoriaAccionesService auditoriaService;
    private final JpaPersonalRepository jpaPersonalRepository;
    private static final String MSG_NOMBRE = " de nombre ";

    public AlmacenResponseDTO registrarAlmacen(AlmacenRequestDTO request) {
        AlmacenEntity entity = toEntity(request);
        AlmacenEntity saved = repository.save(entity);
        
        // Registrar auditoría de creación de almacén
        String regdOrdn = "Registro de almacén";
        auditoriaService.registrarAuditoriaConTipoMaestro(
                Constantes.MODULO_ALMACEN_ITINERANTE,
                Constantes.ACCION_CREACION,
                regdOrdn + " N° " + saved.getId() + MSG_NOMBRE + saved.getNombre(),
                regdOrdn + " N° " + saved.getId() + MSG_NOMBRE + saved.getNombre(),
                "",
                "");

        return toDTO(saved);
    }

    public Page<AlmacenDTO> listarPorEps(Integer epsId, Integer pagina, Integer tamanioPagina) {
        Pageable pageable = PageRequest.of(
            pagina != null ? pagina - 1 : 0,
            tamanioPagina != null ? tamanioPagina : 10
        );
        Page<AlmacenEntity> almacenPage = repository.findByEps_IdAndEsEliminadoFalse(epsId, pageable);
        return almacenPage.map(this::toAlmacenDTO);
    }

    public List<AlmacenSelectorDTO> listarTodos(Integer epsId) {
        List<AlmacenEntity> entities = repository.findByEps_IdAndEsEliminadoFalse(epsId);
        return toSelectorDTOList(entities);
    }

    public AlmacenResponseDTO editarAlmacen(AlmacenRequestDTO request) {
        AlmacenEntity entity = repository.findById(request.getAlmacenId())
                .orElseThrow(() -> new AlmacenException("No se encontró almacén con id: " + request.getAlmacenId()));

        // Registrar auditoría de edición de mantenimiento
        List<String> camposEditar = List.of("nombre", "descripcion", "ubicacion", "latitud", "longitud");
        String valoresAnteriores = LogAuditoriaJson.extraerCamposComoJson(entity, camposEditar);
        String valoresNuevos = LogAuditoriaJson.extraerCamposComoJson(request, camposEditar);

        // Actualizamos los datos
        PersonalEntity personalEntity = jpaPersonalRepository.findByIdAndEsEliminadoFalse(request.getPersonalId())
                .orElseThrow(() -> new AlmacenException("No se encontró Personal con id : " + request.getPersonalId()));
        entity.setEncargado(personalEntity);
        entity.setNombre(request.getNombre());
        entity.setDescripcion(request.getDescripcion());
        entity.setUbicacion(request.getUbicacion());
        entity.setLatitud(request.getLatitud());
        entity.setLongitud(request.getLongitud());
        entity.setFechaModificacion(LocalDateTime.now());

        AlmacenEntity updated = repository.save(entity);

        //Registrar auditoría de edición de materiales
        String editOrdn = "Edición de almacén de código N° ";
        auditoriaService.registrarAuditoriaConTipoMaestro(
                Constantes.MODULO_ALMACEN_ITINERANTE,
                Constantes.ACCION_ACTUALIZACION,
                editOrdn + updated.getId() + MSG_NOMBRE + updated.getNombre(),
                "", valoresNuevos,
                valoresAnteriores);

        return toDTO(updated);
    }

    public void eliminarAlmacen(Integer id) {
        AlmacenEntity entity = repository.findById(id)
                .orElseThrow(() -> new AlmacenException("No se encontró almacén con id: " + id));

        entity.setEsEliminado(true);
        entity.setFechaModificacion(LocalDateTime.now());

        repository.save(entity);
    }

    public AlmacenEntity toEntity(AlmacenRequestDTO dto) {
        AlmacenEntity entity = new AlmacenEntity();
        EpsEntity epsEntity = jpaEpsRepository.findById(dto.getEpsId())
                .orElseThrow(() -> new AlmacenException("No se encontró Eps con id : " + dto.getEpsId()));
        entity.setEps(epsEntity);
        PersonalEntity personalEntity = jpaPersonalRepository.findByIdAndEsEliminadoFalse(dto.getPersonalId())
                .orElseThrow(() -> new AlmacenException("No se encontró Personal con id : " + dto.getPersonalId()));
        entity.setEncargado(personalEntity);
        entity.setNombre(dto.getNombre());
        entity.setDescripcion(dto.getDescripcion());
        entity.setUbicacion(dto.getUbicacion());
        entity.setLatitud(dto.getLatitud());
        entity.setLongitud(dto.getLongitud());
        entity.setEsEliminado(false);
        entity.setFechaCreacion(LocalDateTime.now());
        return entity;
    }

    public AlmacenResponseDTO toDTO(AlmacenEntity entity) {
        AlmacenResponseDTO dto = new AlmacenResponseDTO();
        dto.setId(entity.getId());
        dto.setEpsId(entity.getEps().getId());
        dto.setNombre(entity.getNombre());
        dto.setDescripcion(entity.getDescripcion());
        dto.setUbicacion(entity.getUbicacion());
        dto.setLatitud(entity.getLatitud());
        dto.setLongitud(entity.getLongitud());
        dto.setPersonalId(entity.getEncargado() != null ? entity.getEncargado().getId() : null);
        dto.setNombreEncargado(entity.getEncargado() != null ? entity.getEncargado().getNombreCompleto() : null);
        dto.setCorreoEncargado(entity.getEncargado() != null ? entity.getEncargado().getCorreoNotificacion() : null);
        dto.setEsEliminado(entity.getEsEliminado());
        dto.setFechaCreacion(entity.getFechaCreacion());
        dto.setFechaModificacion(entity.getFechaModificacion());
        return dto;
    }

    public AlmacenDTO toAlmacenDTO(AlmacenEntity entity) {
        if (entity == null) return null;
        return new AlmacenDTO(
            entity.getId(),
            entity.getNombre(),
            entity.getDescripcion(),
            entity.getUbicacion(),
            entity.getLatitud(),
            entity.getLongitud(),
            entity.getEncargado() != null ? entity.getEncargado().getId() : null,
            entity.getEncargado() != null ? entity.getEncargado().getNombreCompleto() : null,
            entity.getEncargado() != null ? entity.getEncargado().getCorreoNotificacion() : null
        );
    }

    public List<AlmacenDTO> toDTOList(List<AlmacenEntity> entities) {
        return entities.stream()
                .map(this::toAlmacenDTO)
                .toList();
    }

    public AlmacenSelectorDTO toAlmacenSelectorDTO(AlmacenEntity entity) {
        if (entity == null) return null;
        return new AlmacenSelectorDTO(
            entity.getId(),
            entity.getNombre(),
            entity.getEncargado() != null ? entity.getEncargado().getId() : null,
            entity.getEncargado() != null ? entity.getEncargado().getNombreCompleto() : null
        );
    }

    public List<AlmacenSelectorDTO> toSelectorDTOList(List<AlmacenEntity> entities) {
        return entities.stream()
                .map(this::toAlmacenSelectorDTO)
                .toList();
    }
}
