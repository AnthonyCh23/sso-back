package org.core.otass.application.service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.core.otass.application.dto.AdjuntoCuadrillaDTO;
import org.core.otass.application.dto.ArchivoAdjuntoResponseDTO;
import org.core.otass.application.dto.CuadrillaNombreResponseDTO;
import org.core.otass.application.dto.CuadrillaOrdenDTO;
import org.core.otass.application.dto.CuadrillaRequestDTO;
import org.core.otass.application.dto.CuadrillaResponseDTO;
import org.core.otass.application.dto.HistorialCuadrillaResponseDTO;
import org.core.otass.application.dto.ListadoNombreCuadrillaDTO;
import org.core.otass.application.dto.PersonalCuadrillaDTO;
import org.core.otass.application.dto.cuadrilla.CuadrillaPlacarequestDTO;
import org.core.otass.application.dto.cuadrilla.CuadrillaResumenDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.domain.exception.CuadrillaException;
import org.core.otass.domain.exception.DispositivoMovilException;
import org.core.otass.domain.model.AdjuntoCuadrilla;
import org.core.otass.infrastructure.persistence.entity.AdjuntoCuadrillaEntity;
import org.core.otass.infrastructure.persistence.entity.ColorEntity;
import org.core.otass.infrastructure.persistence.entity.CuadrillaDispositivoEntity;
import org.core.otass.infrastructure.persistence.entity.CuadrillaOrdenEntity;
import org.core.otass.infrastructure.persistence.entity.DispositivoMovilEntity;
import org.core.otass.infrastructure.persistence.entity.EpsEntity;
import org.core.otass.infrastructure.persistence.entity.HistorialCuadrillaEntity;
import org.core.otass.infrastructure.persistence.entity.IconoEntity;
import org.core.otass.infrastructure.persistence.entity.MaestroEstadoEntity;
import org.core.otass.infrastructure.persistence.entity.MaestroTipoEntity;
import org.core.otass.infrastructure.persistence.entity.PersonalCuadrillaEntity;
import org.core.otass.infrastructure.persistence.entity.PersonalEntity;
import org.core.otass.infrastructure.persistence.entity.PlacaEntity;
import org.core.otass.infrastructure.persistence.repository.JpaAdjuntoCuadrillaRepository;
import org.core.otass.infrastructure.persistence.repository.JpaColorRepository;
import org.core.otass.infrastructure.persistence.repository.JpaCuadrillaDispositivoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaCuadrillaRepository;
import org.core.otass.infrastructure.persistence.repository.JpaDispositivoMovilRepository;
import org.core.otass.infrastructure.persistence.repository.JpaHistorialCuadrillaRepository;
import org.core.otass.infrastructure.persistence.repository.JpaIconoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroEstadoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroTipoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaOrdenTrabajoCuadrillaRepository;
import org.core.otass.infrastructure.persistence.repository.JpaPersonalCuadrillaRepository;
import org.core.otass.infrastructure.persistence.repository.JpaPersonalRepository;
import org.core.otass.infrastructure.persistence.repository.JpaPlacaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CuadrillaOrdenService {

    @Value("${ftp.cuadrilla.path}")
    private String cuadrillaFtpPath;

    private final JpaMaestroTipoRepository jpaMaestroTipoRepository;
    private final JpaIconoRepository jpaIconoRepository;
    private final FtpService ftpService;
    private final JpaAdjuntoCuadrillaRepository jpaAdjuntoCuadrillaRepository;
    private final JpaColorRepository jpaColorRepository;
    private final JpaHistorialCuadrillaRepository jpaHistorialCuadrillaRepository;
    private final JpaCuadrillaRepository jpaRepository;
    private final JpaMaestroEstadoRepository jpaMaestroEstadoRepository;
    private final JpaPersonalRepository jpaPersonalRepository;
    private final JpaPersonalCuadrillaRepository jpaPersonalCuadrillaRepository;
    private final LogAuditoriaAccionesService logAuditoriaAccionesService;
    private final JpaCuadrillaDispositivoRepository jpaCuadrillaDispositivoRepository;
    private final JpaDispositivoMovilRepository jpaDispositivoMovilRepository;
    private final JpaOrdenTrabajoCuadrillaRepository jpaOrdenTrabajoCuadrillaRepository;
    private final JpaPlacaRepository jpaPlacaRepository;

    public CuadrillaOrdenDTO obtenerFiltradoCuadrillaOrden(Integer idCuadrilla) {
        return jpaRepository.obtenerFiltradoCuadrillaOrden(idCuadrilla);
    }

    public CuadrillaOrdenEntity registrarCuadrilla(CuadrillaRequestDTO dto) {
        PersonalEntity encargado = jpaPersonalRepository
                .findByIdAndEsEliminadoFalseAndEps_Id(dto.getTecnicoEncargadoId(), dto.getEpsId())
                .orElseThrow(() -> new CuadrillaException(Constantes.MENSAJE_ENCARGADO_NO_ENCONTRADO));

        if (dto.getNroTelefonoEncargado() != null
                && !dto.getNroTelefonoEncargado().equals(encargado.getNumeroTelefono())) {
            String anteriorTelefono = encargado.getNumeroTelefono();
            encargado.setNumeroTelefono(dto.getNroTelefonoEncargado());
            encargado.setFechaModificacion(LocalDateTime.now());
            jpaPersonalRepository.save(encargado);

            logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(
                    Constantes.MODULO_GESTIONCUADRILLAS,
                    Constantes.ACCION_ACTUALIZACION,
                    "Actualización de número de celular del encargado: " + encargado.getPrimerNombre() + " "
                            + encargado.getApellidoPaterno(),
                    "",
                    dto.getNroTelefonoEncargado(),
                    anteriorTelefono);
        }
        CuadrillaOrdenEntity cuadrilla = new CuadrillaOrdenEntity();
        cuadrilla.setEps(new EpsEntity(dto.getEpsId()));
        cuadrilla.setTipoCuadrilla(new MaestroTipoEntity(dto.getTipoCuadrillaId()));
        cuadrilla.setTipoOrden(new MaestroTipoEntity(dto.getTipoOrdenId()));
        cuadrilla.setTipoMovilidad(new MaestroTipoEntity(dto.getTipoMovilidadId()));
        cuadrilla.setPlaca(new PlacaEntity(dto.getPlacaId()));
        cuadrilla.setNombreCuadrilla(dto.getNombre());
        cuadrilla.setPlacaVehiculo(dto.getPlacaVehiculo());
        cuadrilla.setCantidadCombustible(dto.getCantidadCombustible());
        if (dto.getUsuarioRegistraId() != null) {
            cuadrilla.setUsuarioRegistraId(dto.getUsuarioRegistraId());
        } else {
            cuadrilla.setUsuarioRegistraId(null);
        }
        if (dto.getIconoId() != null) {
            cuadrilla.setIcono(new IconoEntity(dto.getIconoId()));
        } else {
            cuadrilla.setIcono(null);
        }
        if (dto.getColorId() != null) {
            cuadrilla.setColor(new ColorEntity(dto.getColorId()));
        } else {
            cuadrilla.setColor(null);
        }
        cuadrilla.setEsEliminado(false);
        cuadrilla.setFechaCreacion(LocalDateTime.now());
        cuadrilla.setEncargado(encargado);
        CuadrillaOrdenEntity savedCuadrilla = jpaRepository.save(cuadrilla);
        //Relacionar dispositivo movil con la cuadrilla
        DispositivoMovilEntity dispositivo = jpaDispositivoMovilRepository.findByIdAndEsEliminadoFalse(
            dto.getDispositivoMovilId())
            .orElse(null);
        if (dispositivo != null) {
            CuadrillaDispositivoEntity cd = new CuadrillaDispositivoEntity();
            cd.setCuadrilla(savedCuadrilla);
            cd.setDispositivo(dispositivo);
            cd.setFechaCreacion(LocalDateTime.now());

            jpaCuadrillaDispositivoRepository.save(cd);
        }

        logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(
                Constantes.MODULO_GESTIONCUADRILLAS,
                Constantes.ACCION_CREACION,
                "Registro de nueva cuadrilla: " + savedCuadrilla.getNombreCuadrilla(),
                "",
                "",
                "");

        List<PersonalCuadrillaEntity> miembros = dto.getMiembros().stream()
                .map(m -> {
                    PersonalCuadrillaEntity pEntity = new PersonalCuadrillaEntity();
                    pEntity.setCuadrilla(savedCuadrilla);
                    pEntity.setUsuarioRegistraId(dto.getUsuarioRegistraId());
                    pEntity.setEsEliminado(false);
                    pEntity.setFechaCreacion(LocalDateTime.now());
                    pEntity.setPersonal(new PersonalEntity(m.getPersonalId()));
                    MaestroEstadoEntity estado = jpaMaestroEstadoRepository.findByCodigoAndIdentificadorAndEpsIdAndEsEliminadoFalse(
                        "0001", "O001", dto.getEpsId()).orElseThrow(() -> new EntityNotFoundException("Estado no encontrado"));
                    pEntity.setEstadoPersonal(estado);
                    return pEntity;
                })
                .toList();
                    jpaPersonalCuadrillaRepository.saveAll(miembros);

         List<HistorialCuadrillaEntity> historialmiembros = dto.getMiembros().stream()
                .map(m -> {
                    HistorialCuadrillaEntity pEntity = new HistorialCuadrillaEntity();
                    pEntity.setCuadrilla(savedCuadrilla);
                    pEntity.setUsuarioRegistraId(dto.getUsuarioRegistraId());
                    pEntity.setEsEncargado(false);
                    pEntity.setFechaCreacion(LocalDateTime.now());
                    PersonalEntity tecnico = jpaPersonalRepository.findById(m.getPersonalId()).orElse(null);

                    pEntity.setRol(tecnico.getCargo().getCNombre());
                    pEntity.setEps(new EpsEntity(dto.getEpsId()));
                    pEntity.setPersonal(new PersonalEntity(m.getPersonalId()));
                    return pEntity;
                })
                .toList();
        jpaHistorialCuadrillaRepository.saveAll(historialmiembros);

        HistorialCuadrillaEntity historial = new HistorialCuadrillaEntity();
        historial.setCuadrilla(savedCuadrilla);
        historial.setUsuarioRegistraId(dto.getUsuarioRegistraId());
        historial.setFechaCreacion(LocalDateTime.now());
        historial.setEsEncargado(true);
        historial.setPersonal(new PersonalEntity(dto.getTecnicoEncargadoId()));
        historial.setEps(new EpsEntity(dto.getEpsId()));
        PersonalEntity tecnico = jpaPersonalRepository.findById(dto.getTecnicoEncargadoId()).orElse(null);
        historial.setRol(tecnico!=null?tecnico.getCargo().getCNombre():null);
        jpaHistorialCuadrillaRepository.save(historial);

        return savedCuadrilla;
    }

    public CuadrillaResponseDTO obtenerCuadrillaPorId(Integer id, Integer epsId) {
        var cuadrilla = jpaRepository.findByIdAndEps_IdAndEsEliminadoFalse(id, epsId)
                .orElseThrow(() -> new CuadrillaException(Constantes.MENSAJE_CUADRILLA_NO_ENCONTRADA));

        List<PersonalCuadrillaEntity> miembros = jpaPersonalCuadrillaRepository
                .findByCuadrilla_IdAndEsEliminadoFalse(id);

        CuadrillaResponseDTO response = new CuadrillaResponseDTO();
        response.setId(cuadrilla.getId());
        response.setEpsId(epsId);
        response.setTipoCuadrillaId(cuadrilla.getTipoCuadrilla().getId());
        response.setTipoOrdenId(cuadrilla.getTipoOrden().getId());
        response.setUsuarioRegistraId(cuadrilla.getUsuarioRegistraId());
        response.setNombre(cuadrilla.getNombreCuadrilla());
        response.setPlacaVehiculo(cuadrilla.getPlacaVehiculo());
        response.setTipoMovilidadId(cuadrilla.getTipoMovilidad().getId());
        response.setPlacaId(cuadrilla.getPlaca() != null ? cuadrilla.getPlaca().getId() : null);
        response.setCantidadCombustible(cuadrilla.getCantidadCombustible());
        response.setIconoId(cuadrilla.getIcono().getId());
        response.setColorId(cuadrilla.getColor().getId());
        response.setTecnicoEncargadoId(cuadrilla.getEncargado().getId());
        response.setNroTelefonoEncargado(cuadrilla.getEncargado().getNumeroTelefono());
        Optional<CuadrillaDispositivoEntity> dispositivoEntityOpt = jpaCuadrillaDispositivoRepository.findByCuadrilla_Id(id);
        if (dispositivoEntityOpt.isPresent()) {
            CuadrillaDispositivoEntity dispositivoEntity = dispositivoEntityOpt.get();
            if (dispositivoEntity.getDispositivo() != null) {
                Integer dispositivoMovilId = dispositivoEntity.getDispositivo().getId();
                String numeroTelefonoDispositivoMovil = dispositivoEntity.getDispositivo().getNumeroTelefono();
                response.setDispositivoMovilId(dispositivoMovilId);
                response.setNroTelefonoDispositivoMovil(numeroTelefonoDispositivoMovil);
            }
        }

        List<PersonalCuadrillaDTO> miembrosResponse = miembros.stream().map(m -> {
            PersonalCuadrillaDTO miembro = new PersonalCuadrillaDTO();
            miembro.setId(m.getId());
            miembro.setPersonalId(m.getPersonal().getId());
            miembro.setEsEliminado(m.getEsEliminado());
            miembro.setNroTelefono(m.getPersonal().getNumeroTelefono());
            return miembro;
        }).toList();

        response.setMiembros(miembrosResponse);
        List<AdjuntoCuadrillaDTO> adjuntos = jpaAdjuntoCuadrillaRepository.obtenerAdjuntosPorCuadrillaId(id);

        List<ArchivoAdjuntoResponseDTO> imagenesBase64 = adjuntos.stream()
                .map(adj -> {
                    try {
                        ArchivoAdjuntoResponseDTO archivoAdjuntoDto = new ArchivoAdjuntoResponseDTO();
                        archivoAdjuntoDto.setId(adj.getId());
                        archivoAdjuntoDto.setNombreArchivo(adj.getNombreArchivo());
                        String archivoAdjunto = ftpService.downloadFileAsBase64(cuadrillaFtpPath,
                                adj.getNombreArchivo());
                        archivoAdjuntoDto.setArchivoBase64(archivoAdjunto);
                        return archivoAdjuntoDto;
                    } catch (IOException e) {
                        // Se registra el error
                        log.error("Error descargando imagen del FTP: {}", adj.getNombreArchivo(), e);
                        return null;
                    }
                })
                .filter(Objects::nonNull) // elimina los nulls
                .toList();

        if (imagenesBase64.isEmpty()) {
            imagenesBase64 = null;
        }

        response.setArchivosAdjuntos(imagenesBase64);
        return response;
    }

    private Map<String, Object> generarValoresAuditoria(CuadrillaOrdenEntity entity) {
        Map<String, Object> valores = new LinkedHashMap<>();

        // Campos simples
        valores.put("nombreCuadrilla", entity.getNombreCuadrilla());
        valores.put("placaVehiculo", entity.getPlacaVehiculo());
        valores.put("cantidadCombustible", entity.getCantidadCombustible());

        // Relaciones: usar nombres o códigos representativos
        valores.put("placaCodigo", entity.getPlaca() != null ? entity.getPlaca().getCodigo() : null);
        valores.put("tipoCuadrilla", entity.getTipoCuadrilla() != null ? entity.getTipoCuadrilla().getDescripcion() : null);
        valores.put("tipoOrden", entity.getTipoOrden() != null ? entity.getTipoOrden().getDescripcion() : null);
        valores.put("tipoMovilidad", entity.getTipoMovilidad() != null ? entity.getTipoMovilidad().getDescripcion() : null);
        valores.put("icono", entity.getIcono() != null ? entity.getIcono().getNombre() : null); 
        valores.put("color", entity.getColor() != null ? entity.getColor().getNombre() : null); 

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

    public CuadrillaOrdenEntity editarCuadrilla(CuadrillaRequestDTO dto) {
        CuadrillaOrdenEntity cuadrillaActual = jpaRepository
                .findByIdAndEps_IdAndEsEliminadoFalse(dto.getId(), dto.getEpsId())
                .orElseThrow(() -> new CuadrillaException(Constantes.MENSAJE_CUADRILLA_NO_ENCONTRADA));

        Map<String, Object> estadoAnterior = generarValoresAuditoria(cuadrillaActual);

        actualizarCamposSimples(cuadrillaActual, dto);
        actualizarRelacionados(cuadrillaActual, dto);

        Map<Integer, PersonalCuadrillaEntity> mapActuales = jpaPersonalCuadrillaRepository
                .findByCuadrilla_IdAndEsEliminadoFalse(dto.getId()).stream()
                .collect(Collectors.toMap(p -> p.getPersonal().getId(), p -> p));

        Map<Integer, HistorialCuadrillaEntity> mapHistorial = jpaHistorialCuadrillaRepository
                .findByCuadrilla_IdAndCuadrilla_Eps_IdAndFechaEliminacionIsNull(dto.getId(), dto.getEpsId()).stream()
                .collect(Collectors.toMap(h -> h.getPersonal().getId(), h -> h));

        List<PersonalCuadrillaEntity> nuevosMiembros = new ArrayList<>();
        List<HistorialCuadrillaEntity> nuevosHistoriales = new ArrayList<>();

        procesarMiembros(dto, cuadrillaActual, mapActuales, mapHistorial, nuevosMiembros, nuevosHistoriales);

        Map<String, Object> estadoNuevo = generarValoresAuditoria(cuadrillaActual);
        List<String> camposModificados = detectarDiferencias(estadoAnterior, estadoNuevo);

        String valorAnteriorJson = convertirAMapFiltradoJson(estadoAnterior, camposModificados);
        String valorNuevoJson = convertirAMapFiltradoJson(estadoNuevo, camposModificados);

        CuadrillaOrdenEntity saved = jpaRepository.save(cuadrillaActual);
        actualizarCuadrillaDispositivo(saved, dto);

        actualizarTelefonos(nuevosMiembros);

        nuevosMiembros.forEach(m -> m.setCuadrilla(saved));
        jpaPersonalCuadrillaRepository.saveAll(nuevosMiembros);
        jpaHistorialCuadrillaRepository.saveAll(nuevosHistoriales);

        logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(
                Constantes.MODULO_GESTIONCUADRILLAS,
                Constantes.ACCION_ACTUALIZACION,
                "Edición de cuadrilla: " + saved.getNombreCuadrilla(),
                "Modificación de campos generales de la cuadrilla",
                valorNuevoJson,
                valorAnteriorJson);

        return saved;
    }

    private void actualizarCamposSimples(CuadrillaOrdenEntity entidad, CuadrillaRequestDTO dto) {
        entidad.setNombreCuadrilla(dto.getNombre());
        entidad.setPlacaVehiculo(dto.getPlacaVehiculo());
        entidad.setCantidadCombustible(dto.getCantidadCombustible());
        entidad.setUsuarioModificaId(dto.getUsuarioRegistraId());
        entidad.setFechaModificacion(LocalDateTime.now());
    }

    private void procesarMiembros(CuadrillaRequestDTO dto,
                                CuadrillaOrdenEntity cuadrillaActual,
                                Map<Integer, PersonalCuadrillaEntity> mapActuales,
                                Map<Integer, HistorialCuadrillaEntity> mapHistorialActuales,
                                List<PersonalCuadrillaEntity> nuevosMiembros,
                                List<HistorialCuadrillaEntity> nuevosHistoriales) {

        for (PersonalCuadrillaDTO miembroDTO : dto.getMiembros()) {
            if (mapActuales.containsKey(miembroDTO.getPersonalId())) {
                actualizarMiembroExistente(miembroDTO, mapActuales, mapHistorialActuales, nuevosMiembros, nuevosHistoriales, dto);
            } else {
                crearNuevoMiembro(miembroDTO, cuadrillaActual, nuevosMiembros, nuevosHistoriales, dto);
            }
        }
    }

    private void actualizarMiembroExistente(PersonalCuadrillaDTO dto,
                                            Map<Integer, PersonalCuadrillaEntity> mapActuales,
                                            Map<Integer, HistorialCuadrillaEntity> mapHistorial,
                                            List<PersonalCuadrillaEntity> nuevosMiembros,
                                            List<HistorialCuadrillaEntity> nuevosHistoriales,
                                            CuadrillaRequestDTO reqDto) {
        PersonalCuadrillaEntity existente = mapActuales.get(dto.getPersonalId());
        HistorialCuadrillaEntity historial = mapHistorial.get(dto.getPersonalId());

        if (Boolean.TRUE.equals(dto.getEsEliminado())) {
            existente.setEsEliminado(true);
            existente.setFechaEliminacion(LocalDateTime.now());
            historial.setFechaEliminacion(LocalDateTime.now());
        } else {
            existente.setEsEliminado(false);
            actualizarTelefonoSiEsDiferente(existente.getPersonal(), dto.getNroTelefono());
        }

        existente.setFechaModificacion(LocalDateTime.now());
        existente.setUsuarioModificaId(reqDto.getUsuarioRegistraId());
        nuevosMiembros.add(existente);
        nuevosHistoriales.add(historial);
    }

    private void crearNuevoMiembro(PersonalCuadrillaDTO dto,
                                    CuadrillaOrdenEntity cuadrilla,
                                    List<PersonalCuadrillaEntity> nuevosMiembros,
                                    List<HistorialCuadrillaEntity> nuevosHistoriales,
                                    CuadrillaRequestDTO reqDto) {
        PersonalEntity personal = jpaPersonalRepository
                .findByIdAndEsEliminadoFalse(dto.getPersonalId())
                .orElseThrow(() -> new CuadrillaException("Miembro no encontrado"));

        MaestroEstadoEntity estado = jpaMaestroEstadoRepository.findByCodigoAndIdentificadorAndEpsIdAndEsEliminadoFalse(
            "0001", "O001", personal.getEps().getId())
                .orElseThrow(() -> new EntityNotFoundException("Estado no encontrado"));

        PersonalCuadrillaEntity nuevo = new PersonalCuadrillaEntity();
        nuevo.setEstadoPersonal(estado);
        nuevo.setPersonal(personal);
        nuevo.setCuadrilla(cuadrilla);
        nuevo.setUsuarioRegistraId(reqDto.getUsuarioRegistraId());
        nuevo.setFechaCreacion(LocalDateTime.now());
        nuevo.setEsEliminado(false);
        nuevosMiembros.add(nuevo);

        HistorialCuadrillaEntity historial = new HistorialCuadrillaEntity();
        historial.setPersonal(personal);
        historial.setCuadrilla(cuadrilla);
        historial.setUsuarioRegistraId(reqDto.getUsuarioRegistraId());
        historial.setFechaCreacion(LocalDateTime.now());
        historial.setEsEncargado(false);
        historial.setEps(new EpsEntity(reqDto.getEpsId()));
        historial.setRol(personal.getCargo() != null ? personal.getCargo().getCNombre() : null);
        nuevosHistoriales.add(historial);
    }

    private void actualizarCuadrillaDispositivo(CuadrillaOrdenEntity savedCuadrilla, CuadrillaRequestDTO dto) {
        if (dto.getDispositivoMovilId() != null) {
            DispositivoMovilEntity nuevoDispositivo = jpaDispositivoMovilRepository
                    .findByIdAndEsEliminadoFalse(dto.getDispositivoMovilId())
                    .orElseThrow(() -> new DispositivoMovilException("Dispositivo móvil no encontrado o eliminado"));

            Optional<CuadrillaDispositivoEntity> existenteOpt =
                    jpaCuadrillaDispositivoRepository.findByCuadrilla_Id(savedCuadrilla.getId());

            if (existenteOpt.isPresent()) {
                CuadrillaDispositivoEntity existente = existenteOpt.get();

                // Solo actualiza si el dispositivo ha cambiado
                if (!Objects.equals(
                        existente.getDispositivo() != null ? existente.getDispositivo().getId() : null,
                        nuevoDispositivo.getId())) {
                    existente.setDispositivo(nuevoDispositivo);
                    existente.setUsuarioEncargadoId(dto.getUsuarioRegistraId());
                    existente.setFechaModificacion(LocalDateTime.now());
                    jpaCuadrillaDispositivoRepository.save(existente);
                }
            } else {
                // Crear nuevo si no existe
                CuadrillaDispositivoEntity nuevo = new CuadrillaDispositivoEntity();
                nuevo.setCuadrilla(savedCuadrilla);
                nuevo.setDispositivo(nuevoDispositivo);
                nuevo.setUsuarioEncargadoId(dto.getUsuarioRegistraId());
                nuevo.setFechaCreacion(LocalDateTime.now());
                jpaCuadrillaDispositivoRepository.save(nuevo);
            }
        }
    }

    private void actualizarTelefonos(List<PersonalCuadrillaEntity> miembros) {
        for (PersonalCuadrillaEntity m : miembros) {
            PersonalEntity personal = jpaPersonalRepository.findById(m.getPersonal().getId())
                    .orElseThrow(() -> new EntityNotFoundException("Personal no encontrado"));

            String nuevo = m.getPersonal().getNumeroTelefono();

            String anterior = personal.getNumeroTelefono();

            if (nuevo != null && !nuevo.equals(anterior)) {
                personal.setNumeroTelefono(nuevo);
                personal.setFechaModificacion(LocalDateTime.now());
            }

            m.setPersonal(personal);
        }
    }

    private void actualizarTelefonoSiEsDiferente(PersonalEntity personal, String nuevoTelefono) {
        if (nuevoTelefono != null && !nuevoTelefono.equals(personal.getNumeroTelefono())) {
            personal.setNumeroTelefono(nuevoTelefono);
            personal.setFechaModificacion(LocalDateTime.now());
        }
    }

    private void actualizarRelacionados(CuadrillaOrdenEntity cuadrilla, CuadrillaRequestDTO dto) {

        PersonalEntity encargadoActual = cuadrilla.getEncargado();

        if(!Objects.equals(encargadoActual.getId(), dto.getTecnicoEncargadoId())){
            PersonalEntity encargadoAntiguo = jpaPersonalRepository
                            .findByIdAndEsEliminadoFalseAndEps_Id(encargadoActual.getId(), dto.getEpsId())
                            .orElseThrow(() -> new CuadrillaException(Constantes.MENSAJE_ENCARGADO_NO_ENCONTRADO));

            HistorialCuadrillaEntity historial = jpaHistorialCuadrillaRepository
                .findByCuadrilla_IdAndPersonal_IdAndFechaEliminacionIsNull(cuadrilla.getId(), encargadoAntiguo.getId());
            historial.setFechaEliminacion(LocalDateTime.now());
            
            jpaHistorialCuadrillaRepository.save(historial);

            HistorialCuadrillaEntity historialnuevo = new HistorialCuadrillaEntity();
            historialnuevo.setCuadrilla(cuadrilla);
            historialnuevo.setUsuarioRegistraId(dto.getUsuarioRegistraId());
            historialnuevo.setFechaCreacion(LocalDateTime.now());
            historialnuevo.setPersonal(new PersonalEntity(dto.getTecnicoEncargadoId()));
            historialnuevo.setEsEncargado(true);
            historialnuevo.setEps(new EpsEntity(dto.getEpsId()));
            
            PersonalEntity tecnico = jpaPersonalRepository.findById(dto.getTecnicoEncargadoId()).orElse(null);
            historialnuevo.setRol(tecnico!=null?tecnico.getCargo().getCNombre():null);
            
            jpaHistorialCuadrillaRepository.save(historialnuevo);

        }

        cuadrilla.setTipoCuadrilla(jpaMaestroTipoRepository.findById(dto.getTipoCuadrillaId())
                .orElseThrow(() -> new CuadrillaException("Tipo de cuadrilla no encontrado")));

        cuadrilla.setTipoOrden(jpaMaestroTipoRepository.findById(dto.getTipoOrdenId())
                .orElseThrow(() -> new CuadrillaException("Tipo de orden no encontrado")));

        cuadrilla.setTipoMovilidad(jpaMaestroTipoRepository.findById(dto.getTipoMovilidadId())
                .orElseThrow(() -> new CuadrillaException("Tipo de movilidad no encontrado")));

        if (dto.getIconoId() != null) {
            cuadrilla.setIcono(jpaIconoRepository.findByIdAndEsEliminadoFalse(dto.getIconoId()).orElse(null));
        } else {
            cuadrilla.setIcono(null);
        }

        if (dto.getPlacaId() != null) {
            cuadrilla.setPlaca(jpaPlacaRepository.findByIdAndEsEliminadoFalse(dto.getPlacaId())
                    .orElse(null));
        } else {
            cuadrilla.setPlaca(null);
        }

        cuadrilla.setColor(jpaColorRepository.findByIdAndEsEliminadoFalse(dto.getColorId()).orElse(null));

        var encargado = jpaPersonalRepository
                .findByIdAndEsEliminadoFalseAndEps_Id(dto.getTecnicoEncargadoId(), dto.getEpsId())
                .orElseThrow(() -> new CuadrillaException(Constantes.MENSAJE_ENCARGADO_NO_ENCONTRADO));

        if (dto.getNroTelefonoEncargado() != null
                && !dto.getNroTelefonoEncargado().equals(encargado.getNumeroTelefono())) {
            encargado.setNumeroTelefono(dto.getNroTelefonoEncargado());
            encargado.setFechaModificacion(LocalDateTime.now());
            jpaPersonalRepository.save(encargado);
        }

        cuadrilla.setEncargado(encargado);

    }

    public void guardarAdjuntos(List<MultipartFile> archivos, CuadrillaOrdenEntity cuadrillaEntity) {
        var cuadrilla = jpaRepository.findByIdAndEps_IdAndEsEliminadoFalse(cuadrillaEntity.getId(),
                cuadrillaEntity.getEps().getId())
                .orElseThrow(() -> new EntityNotFoundException(Constantes.MENSAJE_CUADRILLA_NO_ENCONTRADA));

        int correlativo = 1;

        for (MultipartFile archivo : archivos) {
            try {
                String originalFilename = archivo.getOriginalFilename();
                String extension = Objects.requireNonNull(originalFilename)
                        .substring(originalFilename.lastIndexOf('.') + 1);
                int year = LocalDateTime.now().getYear();
                String nombreFinal = String.format("%d%05d%04d.%s", year, cuadrillaEntity.getId(), correlativo++,
                        extension);

                if (archivo == null || archivo.isEmpty()) {
                    throw new CuadrillaException("Archivo vacío o nulo: " + archivo.getOriginalFilename());
                }
                ftpService.uploadFile(cuadrillaFtpPath, nombreFinal, archivo.getInputStream());

                var adjunto = new AdjuntoCuadrilla();
                adjunto.setCuadrillaId(cuadrilla.getId());
                adjunto.setFormato(extension);
                adjunto.setNombreArchivo(nombreFinal);
                AdjuntoCuadrillaEntity entity = new AdjuntoCuadrillaEntity();
                entity.setCuadrilla(cuadrilla);
                entity.setId(adjunto.getId());
                entity.setNombreArchivo(adjunto.getNombreArchivo());
                entity.setFormato(adjunto.getFormato());
                entity.setFechaCreacion(LocalDateTime.now());
                entity.setFechaModificacion(LocalDateTime.now());
                jpaAdjuntoCuadrillaRepository.save(entity);

            } catch (IOException e) {
                log.error("Error subiendo archivo '{}' al FTP", archivo.getOriginalFilename(), e);
                throw new CuadrillaException("Error al subir imagen: " + archivo.getOriginalFilename(), e);
            }
        }
    }

    public void eliminarCuadrilla(Integer cuadrillaId, Integer epsId, Integer usuarioModificaId) {
        CuadrillaOrdenEntity cuadrilla = jpaRepository.findByIdAndEps_IdAndEsEliminadoFalse(cuadrillaId, epsId)
                .orElseThrow(() -> new EntityNotFoundException(Constantes.MENSAJE_CUADRILLA_NO_ENCONTRADA));

        // Verificar si la cuadrilla tiene órdenes activas
        if (!jpaOrdenTrabajoCuadrillaRepository.existsCuadrillaConOrdenActiva(cuadrillaId, List.of("0002", "0008"))){
            // Eliminar lógicamente miembros
            List<PersonalCuadrillaEntity> miembros = jpaPersonalCuadrillaRepository
                    .findByCuadrilla_IdAndEsEliminadoFalse(cuadrillaId);
            miembros.forEach(m -> {
                m.setEsEliminado(true);
                m.setFechaModificacion(LocalDateTime.now());
                m.setUsuarioModificaId(usuarioModificaId);
            });
            jpaPersonalCuadrillaRepository.saveAll(miembros);

            // Eliminar lógicamente cuadrilla
            cuadrilla.setEsEliminado(true);
            cuadrilla.setFechaModificacion(LocalDateTime.now());
            cuadrilla.setUsuarioModificaId(usuarioModificaId);
            jpaRepository.save(cuadrilla);
            logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(
                    Constantes.MODULO_GESTIONCUADRILLAS,
                    Constantes.ACCION_ELIMINACION,
                    "Eliminación de cuadrilla: " + cuadrilla.getNombreCuadrilla(),
                    "",
                    "",
                    "");
        } else {
            log.error("No se puede eliminar la cuadrilla {} porque tiene órdenes activas", cuadrillaId);
            throw new CuadrillaException("No se puede eliminar la cuadrilla porque tiene órdenes activas");
        }
    }

    public CuadrillaNombreResponseDTO buscarPorNombreYEps(String nombreCuadrilla, Integer epsId) {
        Optional<CuadrillaOrdenEntity> cuadrillaOpt = jpaRepository
                .findByNombreCuadrillaAndEps_IdAndEsEliminadoFalse(nombreCuadrilla, epsId);

        if (cuadrillaOpt.isPresent()) {
            return new CuadrillaNombreResponseDTO(true, "El nombre de cuadrilla ya se encuentra registrado");
        }

        return new CuadrillaNombreResponseDTO(false, "El nombre de cuadrilla está disponible para su registro");
    }

    public void eliminarAdjuntosPorIdCuadrilla(Integer idCuadrilla) {
        List<AdjuntoCuadrillaDTO> adjuntos = jpaAdjuntoCuadrillaRepository.obtenerAdjuntosPorCuadrillaId(idCuadrilla);

        for (AdjuntoCuadrillaDTO adjunto : adjuntos) {
            boolean eliminado = ftpService.deleteFile(cuadrillaFtpPath, adjunto.getNombreArchivo());
            if (!eliminado) {
                log.error("No se pudo eliminar el archivo '{}' del FTP", adjunto.getNombreArchivo());
                throw new CuadrillaException("Error al eliminar imagen del FTP: " + adjunto.getNombreArchivo());
            }
        }

        List<Integer> ids = adjuntos.stream()
                .map(AdjuntoCuadrillaDTO::getId)
                .toList();

        jpaAdjuntoCuadrillaRepository.deleteAllById(ids);

    }

    public List<ListadoNombreCuadrillaDTO> listarCuadrillasPorEps(Integer epsId) {
        return jpaRepository.obtenerNombresPorEpsId(epsId);
    }

    public CuadrillaOrdenDTO obtenerCuadrillaPorCorreoYeps(String correo, Integer epsId) {
        CuadrillaOrdenEntity entidad = jpaRepository
                .findTopByEncargado_CorreoNotificacionAndEps_IdAndEsEliminadoFalseOrderByIdDesc(correo, epsId)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró la cuadrilla para el correo y EPS indicados"));

        return new CuadrillaOrdenDTO(
              entidad.getId(),
                entidad.getNombreCuadrilla(),
                entidad.getEncargado().getCorreoNotificacion(),
                entidad.getTipoCuadrilla().getNombre(),
                entidad.getColor() != null ? entidad.getColor().getNombre() : null,
                entidad.getColor() != null ? entidad.getColor().getRgb() : null,
                entidad.getIcono() != null ? entidad.getIcono().getNombre() : null,
                entidad.getIcono() != null ? entidad.getIcono().getLink() : null);
    }
    public Page<HistorialCuadrillaResponseDTO> obtenerHistorialCuadrillaPorId(Integer idCuadrilla, Integer idEps, LocalDateTime fechaInicio, LocalDateTime fechaFin,
     Integer pagina, Integer tamanioPagina) {

        Pageable pageable = PageRequest.of(pagina - 1, tamanioPagina); //
        return jpaHistorialCuadrillaRepository.obtenerListaHistorialConFiltros(idCuadrilla, idEps, fechaInicio, fechaFin,pageable);

    }

    public List<CuadrillaResumenDTO> obtenerCuadrillasPorTipoMovilidadYPlaca(CuadrillaPlacarequestDTO filtro) {
        return jpaRepository.findByTipoMovilidad_IdAndPlaca_IdAndEsEliminadoFalse(filtro.tipoMovilidadId(), filtro.placaId())
                .stream()
                .map(c -> new CuadrillaResumenDTO(c.getId(), c.getNombreCuadrilla()))
                .toList();
    }
}
