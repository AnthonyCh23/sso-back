package org.core.otass.application.service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.core.otass.application.dto.ArchivoAdjuntoResponseDTO;
import org.core.otass.application.dto.PersonalDetalleDTO;
import org.core.otass.application.dto.PersonalFiltroDTO;
import org.core.otass.application.dto.PersonalFiltroRequestDTO;
import org.core.otass.application.dto.PersonalResponseDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.domain.exception.CuadrillaException;
import org.core.otass.domain.exception.PersonalException;
import org.core.otass.domain.model.MaestroGeneral;
import org.core.otass.infrastructure.persistence.entity.CargoEntity;
import org.core.otass.infrastructure.persistence.entity.MaestroTipoEntity;
import org.core.otass.infrastructure.persistence.entity.PersonalEntity;
import org.core.otass.infrastructure.persistence.repository.JpaCargoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaEpsRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroGeneralRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroTipoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaPersonalRepository;
import org.core.otass.infrastructure.persistence.specification.PersonalSpecification;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class PersonalService {

    private final JpaPersonalRepository jpaPersonalRepository;
    private final JpaEpsRepository jpaEpsRepository;
    private final JpaMaestroTipoRepository jpaMaestroTipoRepository;
    private final JpaCargoRepository jpaCargoRepository;
    private final LogAuditoriaAccionesService logAuditoriaAccionesService;
    private final JpaMaestroGeneralRepository jpaMaestroGeneralRepository;
    private final FtpService ftpService;
    @Value("${ftp.plantillaExcelPersonal.path}")
    private String uploadPath;

    public List<PersonalResponseDTO> listarResponsablesPorEps(PersonalFiltroRequestDTO request) {
        return jpaPersonalRepository.obtenerPersonal(request.getEsResponsable(), request.getEpsId());
    }

    // Nuevo método para filtrar personal con filtros opcionales
    public List<PersonalDetalleDTO> filtrarPersonal(PersonalFiltroDTO filtro) {
        var spec = PersonalSpecification.filtrar(
            filtro.getEpsId(),
            filtro.getCargoId(),
            filtro.getNTipoDocumentoId(),
            filtro.getNumeroDocumento(),
            filtro.getApellido(),
            filtro.getEsEliminado(),
            filtro.getApellidoPaterno(),
            filtro.getPrimerNombre()
        );
        return jpaPersonalRepository.findAll(spec)
                .stream()
                .map(this::toDetalleDTO)
                .toList();
    }
    
    public PersonalDetalleDTO obtenerPersonalPorId(Integer id) {
        var entidad = jpaPersonalRepository.findById(id)
            .orElseThrow(() -> new PersonalException("No se encontró personal con ID: " + id));
        return toDetalleDTO(entidad);
    }

    public Page<PersonalDetalleDTO> filtrarPersonalPaginado(PersonalFiltroDTO filtro, int pagina, int tamanioPagina) {
        var spec = PersonalSpecification.filtrar(
            filtro.getEpsId(),
            filtro.getCargoId(),
            filtro.getNTipoDocumentoId(),
            filtro.getNumeroDocumento(),
            filtro.getApellido(),
            filtro.getEsEliminado(),
            filtro.getApellidoPaterno(),
            filtro.getPrimerNombre()
        );
        Pageable pageable = PageRequest.of(pagina - 1, tamanioPagina); // Spring Data empieza en 0
        return jpaPersonalRepository.findAll(spec, pageable)
                .map(this::toDetalleDTO);
    }

    // Método para mapear Entity a DTO
    private PersonalDetalleDTO toDetalleDTO(PersonalEntity entity) {
        PersonalDetalleDTO dto = new PersonalDetalleDTO();
        dto.setPersonalId(entity.getId());
        dto.setEpsId(entity.getEps() != null ? entity.getEps().getId() : null);
        dto.setNombreEps(entity.getEps() != null ? entity.getEps().getNombre() : null);
        dto.setCargoId(entity.getCargo() != null ? entity.getCargo().getId() : null);
        dto.setNombreCargo(entity.getCargo() != null ? entity.getCargo().getCNombre() : null);
        dto.setPrimerNombre(entity.getPrimerNombre());
        dto.setSegundoNombre(entity.getSegundoNombre());
        dto.setApellidoPaterno(entity.getApellidoPaterno());
        dto.setApellidoMaterno(entity.getApellidoMaterno());
        dto.setSexo(entity.getSexo());
        dto.setTipoDocumentoId(entity.getTipoDocumento() != null ? entity.getTipoDocumento().getId() : null);
        dto.setDescripcionTipoDocumento(
                entity.getTipoDocumento() != null ? entity.getTipoDocumento().getDescripcion() : null);
        dto.setNumeroDocumento(entity.getNumeroDocumento());
        dto.setFoto(entity.getFoto());
        dto.setNumeroTelefono(entity.getNumeroTelefono());
        dto.setEsResponsableCuadrilla(entity.getEsResponsableCuadrilla());
        dto.setCorreoNotificacion(entity.getCorreoNotificacion());
        dto.setAreaJerarquica(entity.getAreaJerarquica());
        dto.setEsEliminado(entity.getEsEliminado());
        return dto;
    }

    public PersonalDetalleDTO crearPersonal(PersonalDetalleDTO dto) {
        PersonalEntity entity = new PersonalEntity();
        mapDtoToEntity(dto, entity);
        entity.setEsEliminado(false);
        entity.setFechaCreacion(LocalDateTime.now());
        // Aquí puedes setear fechas de creación si tienes esos campos
        return toDetalleDTO(jpaPersonalRepository.save(entity));
    }

    private Map<String, Object> generarValoresAuditoriaPersonal(PersonalEntity p) {
        Map<String, Object> valores = new LinkedHashMap<>();

        valores.put("primerNombre", p.getPrimerNombre());
        valores.put("segundoNombre", p.getSegundoNombre());
        valores.put("apellidoPaterno", p.getApellidoPaterno());
        valores.put("apellidoMaterno", p.getApellidoMaterno());
        valores.put("numeroDocumento", p.getNumeroDocumento());
        valores.put("numeroTelefono", p.getNumeroTelefono());
        valores.put("correoNotificacion", p.getCorreoNotificacion());
        
        valores.put("sexo", p.getSexo());
        valores.put("esResponsableCuadrilla", p.getEsResponsableCuadrilla());

        // Relaciones (como nombres o descripciones)
        valores.put("cargo", p.getCargo() != null ? p.getCargo().getCNombre() : null);
        valores.put("tipoDocumento", p.getTipoDocumento() != null ? p.getTipoDocumento().getDescripcion() : null);

        return valores;
    }

    private List<String> detectarDiferencias(Map<String, Object> antes, Map<String, Object> despues) {
        List<String> modificados = new ArrayList<>();
        for (Map.Entry<String, Object> entry : antes.entrySet()) {
            String clave = entry.getKey();
            Object valAntes = entry.getValue();
            Object valDespues = despues.get(clave);
            if (!Objects.equals(valAntes, valDespues)) {
                modificados.add(clave);
            }
        }
        return modificados;
    }

    private String convertirAMapFiltradoJson(Map<String, Object> data, List<String> campos) {
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> filtrado = new LinkedHashMap<>();
        for (String campo : campos) {
            filtrado.put(campo, data.get(campo));
        }
        try {
            return mapper.writeValueAsString(filtrado);
        } catch (JsonProcessingException e) {
            log.error("Error al serializar JSON de auditoría: {}", e.getMessage(), e);
            return "{}";
        }
    }

    @Transactional
    public PersonalDetalleDTO modificarPersonal(Integer id, PersonalDetalleDTO dto) {
        PersonalEntity entity = jpaPersonalRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Personal no encontrado"));

        Map<String, Object> estadoAnterior = generarValoresAuditoriaPersonal(entity);

        actualizarRelaciones(dto, entity);
        actualizarCamposSimples(dto, entity);

        entity.setFechaModificacion(LocalDateTime.now());

        Map<String, Object> estadoNuevo = generarValoresAuditoriaPersonal(entity);
        List<String> camposModificados = detectarDiferencias(estadoAnterior, estadoNuevo);

        String valorAnteriorJson = convertirAMapFiltradoJson(estadoAnterior, camposModificados);
        String valorNuevoJson = convertirAMapFiltradoJson(estadoNuevo, camposModificados);

        logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(
                Constantes.MODULO_GESTIONPERSONAL,
                Constantes.ACCION_ACTUALIZACION,
                "Actualización de personal: " + entity.getPrimerNombre() + " " + entity.getApellidoPaterno(),
                valorAnteriorJson,
                valorNuevoJson,
                ""
        );

        jpaPersonalRepository.save(entity);
        return toDetalleDTO(entity);
    }

    private void actualizarRelaciones(PersonalDetalleDTO dto, PersonalEntity entity) {
        if (dto.getEpsId() != null) {
            entity.setEps(jpaEpsRepository.findById(dto.getEpsId())
                    .orElseThrow(() -> new EntityNotFoundException("EPS no encontrada")));
        }

        if (dto.getCargoId() != null) {
            entity.setCargo(jpaCargoRepository.findById(dto.getCargoId())
                    .orElseThrow(() -> new EntityNotFoundException("Cargo no encontrado")));
        }

        if (dto.getTipoDocumentoId() != null) {
            MaestroTipoEntity tipoDoc = jpaMaestroTipoRepository.findById(dto.getTipoDocumentoId())
                    .orElseThrow(() -> new PersonalException("Tipo de documento no encontrado"));

            if (dto.getEpsId() != null && !tipoDoc.getEpsId().equals(dto.getEpsId())) {
                throw new PersonalException("El tipo de documento no corresponde a la EPS seleccionada");
            }

            entity.setTipoDocumento(tipoDoc);
        }
    }
    private void actualizarCamposSimples(PersonalDetalleDTO dto, PersonalEntity entity) {
        if (dto.getPrimerNombre() != null) entity.setPrimerNombre(dto.getPrimerNombre());
        if (dto.getSegundoNombre() != null) entity.setSegundoNombre(dto.getSegundoNombre());
        if (dto.getApellidoPaterno() != null) entity.setApellidoPaterno(dto.getApellidoPaterno());
        if (dto.getApellidoMaterno() != null) entity.setApellidoMaterno(dto.getApellidoMaterno());
        if (dto.getSexo() != null) entity.setSexo(dto.getSexo());
        if (dto.getNumeroDocumento() != null) entity.setNumeroDocumento(dto.getNumeroDocumento());
        if (dto.getFoto() != null) entity.setFoto(dto.getFoto());
        if (dto.getNumeroTelefono() != null) entity.setNumeroTelefono(dto.getNumeroTelefono());
        if (dto.getEsResponsableCuadrilla() != null) entity.setEsResponsableCuadrilla(dto.getEsResponsableCuadrilla());
        if (dto.getCorreoNotificacion() != null) entity.setCorreoNotificacion(dto.getCorreoNotificacion());
        if (dto.getAreaJerarquica() != null) entity.setAreaJerarquica(dto.getAreaJerarquica());
        if (dto.getEsEliminado() != null) entity.setEsEliminado(dto.getEsEliminado());
    }
    public void eliminarLogico(Integer id) {
        PersonalEntity entity = jpaPersonalRepository.findById(id).orElseThrow();
        entity.setEsEliminado(true);
        jpaPersonalRepository.save(entity);
        logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(
                Constantes.MODULO_GESTIONPERSONAL,
                Constantes.ACCION_ELIMINACION,
                "Eliminación de personal: " + entity.getPrimerNombre() + "" + entity.getApellidoPaterno(),
                "",
                "",
                "");
    }
    // Método auxiliar para mapear DTO a Entity
    private void mapDtoToEntity(PersonalDetalleDTO dto, PersonalEntity entity) {
        // Si tienes servicios/repositorios para buscar entidades relacionadas, úsalos
        // aquí

        entity.setEps(jpaEpsRepository.findById(dto.getEpsId()).orElse(null));
        if (dto.getCargoId() != null) {
            CargoEntity cargo = jpaCargoRepository.findById(dto.getCargoId())
                    .orElseThrow(() -> new EntityNotFoundException("Cargo no encontrado"));
            entity.setCargo(cargo);
        } else {
            entity.setCargo(null);
        }
        entity.setPrimerNombre(dto.getPrimerNombre());
        entity.setSegundoNombre(dto.getSegundoNombre());
        entity.setApellidoPaterno(dto.getApellidoPaterno());
        entity.setApellidoMaterno(dto.getApellidoMaterno());
        entity.setSexo(dto.getSexo());
        if (dto.getTipoDocumentoId() != null) {
            MaestroTipoEntity tipoDoc = jpaMaestroTipoRepository.findById(dto.getTipoDocumentoId())
                    .orElseThrow(() -> new PersonalException("Tipo de documento no encontrado"));

            if (!tipoDoc.getEpsId().equals(dto.getEpsId())) {
                throw new PersonalException("El tipo de documento no corresponde a la EPS seleccionada");
            }
            entity.setTipoDocumento(tipoDoc);
        } else {
            entity.setTipoDocumento(null);
        }
        entity.setNumeroDocumento(dto.getNumeroDocumento());
        entity.setFoto(dto.getFoto());
        entity.setNumeroTelefono(dto.getNumeroTelefono());
        entity.setEsResponsableCuadrilla(dto.getEsResponsableCuadrilla());
        entity.setCorreoNotificacion(dto.getCorreoNotificacion());
        entity.setAreaJerarquica(dto.getAreaJerarquica());

    }

    public ArchivoAdjuntoResponseDTO descargarPlantilla(String nombreArchivo) {
        try {
            ArchivoAdjuntoResponseDTO adjunto = new ArchivoAdjuntoResponseDTO();
            String archivoAdjunto = ftpService.downloadFileAsBase64(uploadPath, nombreArchivo);
            adjunto.setArchivoBase64(archivoAdjunto);
            return adjunto;

        } catch (IOException e) {
            throw new CuadrillaException("Error descargando imagen del FTP: " + nombreArchivo, e);
        }
    }

    public List<PersonalResponseDTO> listarResponsablesDisponiblesPorEps(PersonalFiltroRequestDTO request) {
        return jpaPersonalRepository.obtenerPersonalDisponible(request.getEsResponsable(), request.getEpsId());
    }

    public List<PersonalResponseDTO> listarResponsablesDisponiblesEdicionPorEps(PersonalFiltroRequestDTO request) {
        return jpaPersonalRepository.obtenerPersonalDisponibleEdicion(request.getEsResponsable(), request.getEpsId(), request.getIdCuadrilla());
    }

    public List<PersonalResponseDTO> obtenerResponsablePorEpsYCorreo(PersonalFiltroRequestDTO request) {
        return jpaPersonalRepository.obtenerPersonalPorCorreo(request.getEsResponsable(), request.getEpsId(), request.getCorreo());
    }

    public List<PersonalResponseDTO> obtenerPersonalPorCargo(PersonalFiltroRequestDTO request) {
        MaestroGeneral maestroGeneral = jpaMaestroGeneralRepository
            .findByEpsIdAndItemAndCodigoAndEsEliminado(request.getEpsId(), 1, Constantes.CODIGO_MAESTRO_GENERAL_LISTADO_ALMACEN, false)
            .orElseThrow(() -> new PersonalException("No se encontró el dato en maestro general"));

        return jpaPersonalRepository.obtenerPersonalPorCargo(request.getEpsId(), maestroGeneral.getValor());
    }

}
