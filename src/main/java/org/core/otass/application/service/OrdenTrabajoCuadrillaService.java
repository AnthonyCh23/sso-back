package org.core.otass.application.service;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.core.otass.application.dto.CuadrillaOrdenDTO;
import org.core.otass.application.dto.EmailRequestDTO;
import org.core.otass.application.dto.MessageDTO;
import org.core.otass.application.dto.NotificationRequest;
import org.core.otass.application.dto.OrdenRutaDTO;
import org.core.otass.application.dto.OrdenTrabajoCuadrillaRequestDTO;
import org.core.otass.application.dto.OrdenTrabajoCuadrillaResponseDTO;
import org.core.otass.application.dto.OrdenTrabajoMasivoDTO;
import org.core.otass.application.dto.PersonalPorcentajeDTO;
import org.core.otass.application.dto.ReasignacionRequestDTO;
import org.core.otass.application.dto.ReasignacionResponseDTO;
import org.core.otass.application.dto.RutaCuadrillaDTO;
import org.core.otass.application.dto.RutaCuadrillaResponseDTO;
import org.core.otass.application.dto.RutaGPSDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.domain.exception.AdjuntoOrdenTrabajoCuadrillaException;
import org.core.otass.domain.exception.CuadrillaException;
import org.core.otass.domain.exception.OrdenTrabajoException;
import org.core.otass.domain.model.AdjuntoCuadrilla;
import org.core.otass.infrastructure.auditoria.*;
import org.core.otass.infrastructure.persistence.entity.AdjuntoOrdenTrabajoCuadrillaEntity;
import org.core.otass.infrastructure.persistence.entity.CuadrillaOrdenEntity;
import org.core.otass.infrastructure.persistence.entity.HistorialEstadoOrdenTrabajoEntity;
import org.core.otass.infrastructure.persistence.entity.MaestroEstadoEntity;
import org.core.otass.infrastructure.persistence.entity.MaestroTipoEntity;
import org.core.otass.infrastructure.persistence.entity.OrdenTrabajoCuadrillaEntity;
import org.core.otass.infrastructure.persistence.entity.OrdenTrabajoEntity;
import org.core.otass.infrastructure.persistence.repository.JpaAdjuntoOrdenTrabajoCuadrillaRepository;
import org.core.otass.infrastructure.persistence.repository.JpaCuadrillaRepository;
import org.core.otass.infrastructure.persistence.repository.JpaHistorialEstadoOrdentrabajo;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroEstadoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroTipoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaOrdenTrabajoCuadrillaRepository;
import org.core.otass.infrastructure.persistence.repository.JpaOrdenTrabajoRepository;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.io.WKBReader;
import org.locationtech.jts.io.WKTWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrdenTrabajoCuadrillaService {

    @Value("${ftp.orden.path}")
    private String ordenFtpPath;

    private final FtpService ftpService;
    private final JpaOrdenTrabajoCuadrillaRepository repository;
    private final JpaAdjuntoOrdenTrabajoCuadrillaRepository jpaAdjuntoRepository;
    private final JpaCuadrillaRepository jpaCuadrillaRepository;
    private final JpaMaestroEstadoRepository jpaMaestroEstadoRepository;
    private final JpaOrdenTrabajoRepository jpaOrdenTrabajoRepository;
    private final JpaHistorialEstadoOrdentrabajo jpaHistorialEstadoOrdentrabajo;
    private final JpaMaestroTipoRepository jpaMaestroTipoRepository;
    private final EmailService emailService;
    private final WhatsappService whatsappService;
    private final LogAuditoriaAccionesService logAuditoriaAccionesService;
    private final FirebaseMessagingService firebaseMessagingService;

    private static final String TEXTO_A_CUADRILLA = " a cuadrilla: ";
    private static final String TEXTO_ASIGNADO_A_CUADRILLA = " asignado a cuadrilla ";
    private static final String TEXTO_ORDEN = "Orden ";

    public List<OrdenRutaDTO> obtenerOrdenesPorCuadrilla(Integer nCuadrillaId) {
        List<OrdenRutaDTO> ordenes = repository.obtenerOrdenesPorCuadrilla(nCuadrillaId);

        ordenes.forEach(orden -> {
            String ubicacion = repository.obtenerUbicacionReferencia(orden.getIdOrdenTrabajo());
            orden.setUbicacionReferencia(ubicacion); 
        });

        return ordenes;
    }

    public String convertirUbicacion(byte[] ubicacionBinaria) {
        try {
            WKBReader reader = new WKBReader();
            Geometry geometry = reader.read(ubicacionBinaria);

            if (!geometry.getGeometryType().equalsIgnoreCase("POLYGON")) {
                throw new IllegalArgumentException("Error: Se esperaba un POLYGON, pero se recibió "
                        + geometry.getGeometryType());
            }

            return new WKTWriter().write(geometry);
        } catch (Exception e) {
            return "Error en conversión: " + e.getMessage();
        }
    }

    public static byte[] hexStringToByteArray(String hex) {
        int len = hex.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                    + Character.digit(hex.charAt(i + 1), 16));
        }
        return data;
    }

    @Auditable(accion = Constantes.ACCION_CONSULTA, modulo = Constantes.MODULO_MONITOREO,
            actividad = "Consulta de ruta por cuadrilla")
    public List<RutaCuadrillaResponseDTO> obtenerRutaPorCuadrilla(Integer nCuadrillaId,
            LocalDate fecDesde, LocalDate fecHasta) {
        LocalDateTime fechaDesde = fecDesde.atStartOfDay(); // Convierte a LocalDateTime con hora
                                                            // 00:00:00
        LocalDateTime fechaHasta = fecHasta.atTime(23, 59, 59); // Convierte a LocalDateTime con
                                                                // hora 23:59:59
        List<RutaCuadrillaDTO> rutas =
                repository.obtenerRutaPorCuadrilla(nCuadrillaId, fechaDesde, fechaHasta);

        if (rutas.isEmpty()) {
            return List.of(); // Retorna una lista vacía en caso de no haber datos
        }

        // Agrupar rutas por fecha
        Map<LocalDate, List<RutaGPSDTO>> rutasAgrupadas = rutas.stream()
                .collect(Collectors.groupingBy(ruta -> ruta.fechaCreacion().toLocalDate(),
                        Collectors.mapping(
                                ruta -> new RutaGPSDTO(ruta.UbicacionGpsId(), ruta.latitud(),
                                        ruta.longitud(), ruta.fechaCreacion().toLocalTime()),
                                Collectors.toList())));

        // Transformar el mapa agrupado en una lista de `RutaCuadrillaResponseDTO` con
        // horaInicio y horaFin
        return rutasAgrupadas.entrySet().stream().map(entry -> {
            List<RutaGPSDTO> rutasDelDia = entry.getValue();

            // Obtener la primera y última hora de las rutas del día
            LocalTime horaInicio = rutasDelDia.get(0).hora();
            LocalTime horaFin = rutasDelDia.get(rutasDelDia.size() - 1).hora();

            return new RutaCuadrillaResponseDTO(rutas.get(0).DispositivoId(),                                
                    rutas.get(0).CuadrillaId(), 
                    entry.getKey(), 
                    horaInicio,
                    horaFin,
                    rutasDelDia
            );
        }).toList();
    }

    public PersonalPorcentajeDTO obtenerPorcentajeOrdenes(Integer personalId) {
        return repository.obtenerPorcentajeOrdenes(personalId);
    }

    @Transactional
    public OrdenTrabajoCuadrillaEntity registrarOrdenTrabajoCuadrilla(
            OrdenTrabajoCuadrillaRequestDTO dto) {
        OrdenTrabajoEntity ordenTrabajoEntity = jpaOrdenTrabajoRepository
                .findByIdAndEps_IdAndEsEliminadoFalse(dto.getOrdenTrabajoId(), dto.getEpsId());

        if (ordenTrabajoEntity == null) {
            throw new IllegalStateException("Orden de Trabajo no encontrada");
        }

        String codigo = Optional.ofNullable(ordenTrabajoEntity.getEstadoOrdenTrabajo())
                .map(MaestroEstadoEntity::getCodigo).orElseThrow(() -> new IllegalStateException(
                        "La Orden de Trabajo no tiene estado o código asignado"));

        if (!"0001".equals(codigo)) {
            throw new IllegalStateException(
                    String.format("Estado debe ser 'Registrado' pero es: %s",
                            ordenTrabajoEntity.getEstadoOrdenTrabajo().getDescripcion()));
        }


        String prioridadAnterior = ordenTrabajoEntity.getPrioridad() != null
                ? ordenTrabajoEntity.getPrioridad().getNombre()
                : "Sin prioridad";

        MaestroEstadoEntity estadoActual = jpaMaestroEstadoRepository
                .findByCodigoAndIdentificadorAndEpsIdAndEsEliminadoFalse("0002", "O001",
                        dto.getEpsId())
                .orElseThrow(() -> new EntityNotFoundException(Constantes.ESTADO_NO_ENCONTRADO));

        OrdenTrabajoCuadrillaEntity entity = toEntity(dto);
        repository.save(entity);

        MaestroEstadoEntity estadoAnterior = ordenTrabajoEntity.getEstadoOrdenTrabajo();

        ordenTrabajoEntity.setSupervisor(entity.getCuadrilla().getEncargado());
        ordenTrabajoEntity.setEstadoOrdenTrabajo(estadoActual);
        ordenTrabajoEntity.setFechaModificacion(LocalDateTime.now());
        ordenTrabajoEntity.setUsuarioModificaId(dto.getUsuarioCreacionId());

        MaestroTipoEntity nuevaPrioridad =
                jpaMaestroTipoRepository.findByIdAndEsEliminadoFalse(dto.getIdPrioridad())
                        .orElseThrow(() -> new EntityNotFoundException(
                                "Prioridad no encontrada con ID: " + dto.getIdPrioridad()));

        ordenTrabajoEntity.setPrioridad(nuevaPrioridad);

        jpaOrdenTrabajoRepository.save(ordenTrabajoEntity);

        String prioridadNueva = nuevaPrioridad.getNombre();

        grabarEnHistorialEstado(ordenTrabajoEntity, estadoAnterior, estadoActual,
                entity.getCuadrilla());


        logAuditoriaAccionesService
                .registrarAuditoriaConTipoMaestro(Constantes.MODULO_ASIGNACION,
                        Constantes.ACCION_CREACION,
                        "Asignación de orden Nro: " + ordenTrabajoEntity.getNumeroOrden()
                                + TEXTO_A_CUADRILLA + entity.getCuadrilla().getNombreCuadrilla(),
                        "", "", "");

        try {
            ObjectMapper mapper = new ObjectMapper();

            Map<String, Object> anterior = new HashMap<>();
            anterior.put("prioridad", prioridadAnterior);
            String valoresAnteriores = mapper.writeValueAsString(anterior);

            Map<String, Object> nuevo = new HashMap<>();
            nuevo.put("prioridad", prioridadNueva);
            String valoresNuevos = mapper.writeValueAsString(nuevo);

            logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(
                    Constantes.MODULO_ASIGNACION, Constantes.ACCION_ACTUALIZACION,
                    "Asignación de orden Nro: " + ordenTrabajoEntity.getNumeroOrden()
                            + " estado cambiado a: " + estadoActual.getDescripcion(),
                    "", valoresNuevos, valoresAnteriores);
            enviarCorreoNotificacion(entity);
        } catch (Exception e) {
            log.warn(Constantes.MENSAJE_CORREO_NO_ENVIADO, ordenTrabajoEntity.getNumeroOrden(),
                    e.getMessage());
        }

        if (Boolean.TRUE.equals(dto.getEsEnvioWssp())) {
            whatsappService.enviarMensaje("51" + dto.getNroCelular(), dto.getMensajeWssp());
            logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(
                    Constantes.MODULO_ASIGNACION, Constantes.ACCION_WHATSAPP,
                    "Asignación de orden, envio mensaje: " + "51" + dto.getNroCelular(), "", "",
                    "");
        }


        enviarNotificacionFirebase(entity.getCuadrilla().getEncargado().getCorreoNotificacion(),
            "Asignación Orden", ordenTrabajoEntity.getNumeroOrden(), entity.getCuadrilla().getNombreCuadrilla(),
            dto.getEpsId());

        return entity;
    }

    public void grabarEnHistorialEstado(OrdenTrabajoEntity ordenTrabajoEntity,
            MaestroEstadoEntity estadoAnterior, MaestroEstadoEntity estadoActual,
            CuadrillaOrdenEntity cuadrilla) {
        HistorialEstadoOrdenTrabajoEntity historial = new HistorialEstadoOrdenTrabajoEntity();
        historial.setOrdenTrabajo(ordenTrabajoEntity);
        historial.setEstadoOrdenAnterior(estadoAnterior);
        historial.setEstadoOrdenNuevo(estadoActual);
        historial.setMotivo(estadoActual.getDescripcion());
        historial.setCuadrilla(cuadrilla);
        historial.setLatitud(ordenTrabajoEntity.getLatitud());
        historial.setLongitud(ordenTrabajoEntity.getLongitud());
        historial.setFechaCreacion(LocalDateTime.now());
        jpaHistorialEstadoOrdentrabajo.save(historial);
    }

    public MessageDTO registroMasivoOrdenTrabajoCuadrilla(OrdenTrabajoCuadrillaRequestDTO dto) {
        List<OrdenTrabajoMasivoDTO> ordenesTrabajo = dto.getOrdenesTrabajo();

        MaestroEstadoEntity estadoRegistrado = jpaMaestroEstadoRepository
                .findByCodigoAndIdentificadorAndEpsIdAndEsEliminadoFalse("0001", "O001",
                        dto.getEpsId())
                .orElseThrow(() -> new EntityNotFoundException("No se encontro estado registrado"));

        List<OrdenTrabajoMasivoDTO> ordenesValidas =
                ordenesTrabajo.stream().filter(ordenTrabajoMasivo -> {
                    OrdenTrabajoEntity ordenTrabajoEntity =
                            jpaOrdenTrabajoRepository.findByIdAndEps_IdAndEsEliminadoFalse(
                                    ordenTrabajoMasivo.getOrdenTrabajoId(), dto.getEpsId());

                    return ordenTrabajoEntity != null && ordenTrabajoEntity.getEstadoOrdenTrabajo()
                            .getId().equals(estadoRegistrado.getId());
                }).toList();

        if (ordenesValidas.isEmpty()) {
            return new MessageDTO("No hay órdenes de trabajo en estado registrado.");
        }

        List<String> ordenesAsignadas = new java.util.ArrayList<>();
        CuadrillaOrdenDTO cuadrillaDTO =
                jpaCuadrillaRepository.obtenerFiltradoCuadrillaOrden(dto.getCuadrillaId());

        for (OrdenTrabajoMasivoDTO ordenTrabajoMasivo : ordenesValidas) {
            OrdenTrabajoCuadrillaEntity entity = new OrdenTrabajoCuadrillaEntity();

            OrdenTrabajoEntity orden =
                    jpaOrdenTrabajoRepository.findById(ordenTrabajoMasivo.getOrdenTrabajoId())
                            .orElseThrow(() -> new EntityNotFoundException("No se encontro Orden"));

            entity.setOrdenTrabajo(orden);

            CuadrillaOrdenEntity cuadrilla = jpaCuadrillaRepository.findById(dto.getCuadrillaId())
                    .orElseThrow(() -> new EntityNotFoundException("No se encontro cuadrilla"));
            entity.setCuadrilla(cuadrilla);

            entity.setEsEliminado(dto.getEsEliminado());
            entity.setInformacionComplementaria(dto.getInformacionComplementaria());
            entity.setEsEnvioWssp(dto.getEsEnvioWssp());
            entity.setNroCelular(dto.getNroCelular());
            entity.setFormatoId(dto.getFormatoId());
            entity.setMensajeWssp(dto.getMensajeWssp());
            entity.setUsuarioCreacionId(dto.getUsuarioCreacionId());
            entity.setFechaCreacion(LocalDateTime.now());
            entity.setEsActual(false);
            entity.setFechaProgramacion(dto.getFechaProgramacion());
            repository.save(entity);

            OrdenTrabajoEntity ordenTrabajoEntity =
                    jpaOrdenTrabajoRepository.findByIdAndEps_IdAndEsEliminadoFalse(
                            ordenTrabajoMasivo.getOrdenTrabajoId(), dto.getEpsId());

            ordenesAsignadas.add(ordenTrabajoEntity.getNumeroOrden());

            MaestroEstadoEntity estadoAnterior = ordenTrabajoEntity.getEstadoOrdenTrabajo();
            MaestroEstadoEntity estadoActual = jpaMaestroEstadoRepository
                    .findByCodigoAndIdentificadorAndEpsIdAndEsEliminadoFalse("0002", "O001",
                            dto.getEpsId())
                    .orElseThrow(() -> new EntityNotFoundException(Constantes.ESTADO_NO_ENCONTRADO));

            String ubicacionReferencia = jpaOrdenTrabajoRepository.findUbicacionReferenciaWkt(
                    ordenTrabajoMasivo.getOrdenTrabajoId(), dto.getEpsId());
            ordenTrabajoEntity.setUbicacionReferencia(ubicacionReferencia);
            ordenTrabajoEntity.setEstadoOrdenTrabajo(estadoActual);
            ordenTrabajoEntity.setFechaModificacion(LocalDateTime.now());
            ordenTrabajoEntity.setUsuarioModificaId(dto.getUsuarioCreacionId());
            ordenTrabajoEntity.setSupervisor(cuadrilla.getEncargado());

            jpaOrdenTrabajoRepository.save(ordenTrabajoEntity);

            grabarEnHistorialEstado(ordenTrabajoEntity, estadoAnterior, estadoActual,
                    entity.getCuadrilla());
            logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(
                    Constantes.MODULO_ASIGNACION, Constantes.ACCION_ACTUALIZACION,
                    "Asignación masiva, de orden Nro: " + ordenTrabajoEntity.getNumeroOrden()
                            + " estado cambiado a: " + estadoActual.getDescripcion(),
                    "", "", "");

        }

        logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(Constantes.MODULO_ASIGNACION,
                Constantes.ACCION_CREACION,
                "Asignación masiva de ordenes Nro: " + String.join(", ", ordenesAsignadas)
                        + TEXTO_A_CUADRILLA + cuadrillaDTO.Cuadrilla(),
                "", "", "");

        if (Boolean.TRUE.equals(dto.getEsEnvioWssp())) {
            try {
                whatsappService.enviarMensaje("51" + dto.getNroCelular(), dto.getMensajeWssp());
                logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(
                        Constantes.MODULO_ASIGNACION, Constantes.ACCION_WHATSAPP,
                        "Asignación masiva, envio mensaje: " + "51" + dto.getNroCelular(), "", "",
                        "");

            } catch (Exception e) {
                log.warn(Constantes.MENSAJE_WHATSAPP_NO_ENVIADO, e.getMessage());
            }
        }

        String mensaje = "La asignación de órdenes fue realizada con éxito.";
        return new MessageDTO(mensaje);
    }

    public OrdenTrabajoCuadrillaEntity toEntity(OrdenTrabajoCuadrillaRequestDTO dto) {
        OrdenTrabajoCuadrillaEntity entity = new OrdenTrabajoCuadrillaEntity();

        if (dto.getOrdenTrabajoId() != null) {
            OrdenTrabajoEntity ordenTrabajoEntity = jpaOrdenTrabajoRepository
                    .findByIdAndEps_IdAndEsEliminadoFalse(dto.getOrdenTrabajoId(), dto.getEpsId());
            if (ordenTrabajoEntity == null) {
                throw new CuadrillaException(
                        "Orden de trabajo no encontrada o no pertenece a la EPS especificada.");
            }
            entity.setOrdenTrabajo(ordenTrabajoEntity);
        }

        CuadrillaOrdenEntity cuadrilla = jpaCuadrillaRepository
                .findByIdAndEps_IdAndEsEliminadoFalse(dto.getCuadrillaId(), dto.getEpsId())
                .orElseThrow(
                        () -> new CuadrillaException(Constantes.MENSAJE_CUADRILLA_NO_ENCONTRADA));
        entity.setCuadrilla(cuadrilla);
        entity.setEsEliminado(dto.getEsEliminado());
        entity.setInformacionComplementaria(dto.getInformacionComplementaria());
        entity.setEsEnvioWssp(dto.getEsEnvioWssp());
        entity.setNroCelular(dto.getNroCelular());
        entity.setFormatoId(dto.getFormatoId());
        entity.setMensajeWssp(dto.getMensajeWssp());
        entity.setUsuarioCreacionId(dto.getUsuarioCreacionId());
        entity.setFechaCreacion(LocalDateTime.now());
        entity.setEsActual(false);
        entity.setFechaProgramacion(dto.getFechaProgramacion());

        return entity;
    }

    @Transactional
    public ReasignacionResponseDTO reasignacionOrdenesACuadrillaManual(
            OrdenTrabajoCuadrillaRequestDTO request) {

        ReasignacionResponseDTO response = new ReasignacionResponseDTO();

        CuadrillaOrdenEntity cuadrilla = jpaCuadrillaRepository.findById(request.getCuadrillaId())
                .orElseThrow(() -> new EntityNotFoundException("Cuadrilla no encontrada"));

        OrdenTrabajoCuadrillaEntity asignacion =
                repository.findByOrdenTrabajo_IdAndEsEliminadoFalse(request.getOrdenTrabajoId());

        if (asignacion != null) {

            if (Objects.equals(cuadrilla.getId(), asignacion.getCuadrilla().getId())) {
                throw new CuadrillaException("Cuadrilla destino no puede ser la misma de origen.");
            }

            MaestroEstadoEntity nuevoEstado = jpaMaestroEstadoRepository
                    .findByCodigoAndIdentificadorAndEpsIdAndEsEliminadoFalse("0008", "O001",
                            request.getEpsId())
                    .orElseThrow(() -> new EntityNotFoundException(Constantes.ESTADO_NO_ENCONTRADO));

            asignacion.setCuadrilla(cuadrilla);
            asignacion.setInformacionComplementaria(request.getInformacionComplementaria());
            asignacion.setEsEnvioWssp(request.getEsEnvioWssp());
            asignacion.setNroCelular(request.getNroCelular());
            asignacion.setFormatoId(request.getFormatoId());
            asignacion.setMensajeWssp(request.getMensajeWssp());
            asignacion.setUsuarioModificaId(request.getUsuarioCreacionId());
            asignacion.setFechaModificacion(LocalDateTime.now());
            asignacion.setEsActual(false);
            asignacion.setFechaProgramacion(request.getFechaProgramacion());
            repository.save(asignacion);

            OrdenTrabajoEntity orden = asignacion.getOrdenTrabajo();

            MaestroEstadoEntity estadoAnterior = orden.getEstadoOrdenTrabajo();
            orden.setEstadoOrdenTrabajo(nuevoEstado);
            orden.setFechaModificacion(LocalDateTime.now());
            orden.setUsuarioModificaId(request.getUsuarioCreacionId());
            orden.setSupervisor(cuadrilla.getEncargado());
            jpaOrdenTrabajoRepository.save(orden);

            HistorialEstadoOrdenTrabajoEntity historial = new HistorialEstadoOrdenTrabajoEntity();
            historial.setOrdenTrabajo(orden);
            historial.setEstadoOrdenAnterior(estadoAnterior);
            historial.setEstadoOrdenNuevo(nuevoEstado);
            historial.setMotivo(nuevoEstado.getDescripcion());
            historial.setCuadrilla(cuadrilla);
            historial.setLatitud(orden.getLatitud());
            historial.setLongitud(orden.getLongitud());
            historial.setFechaCreacion(LocalDateTime.now());
            jpaHistorialEstadoOrdentrabajo.save(historial);

            logAuditoriaAccionesService
                    .registrarAuditoriaConTipoMaestro(Constantes.MODULO_REASIGNACION,
                            Constantes.ACCION_ACTUALIZACION,
                            "Reasignación de orden Nro: " + orden.getNumeroOrden()
                                    + TEXTO_A_CUADRILLA + cuadrilla.getNombreCuadrilla(),
                            "", "", "");

            logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(
                    Constantes.MODULO_REASIGNACION, Constantes.ACCION_ACTUALIZACION,
                    "Cambio de estado en orden Nro: " + orden.getNumeroOrden() + " de "
                            + estadoAnterior.getDescripcion() + " a "
                            + nuevoEstado.getDescripcion(),
                    "", "", "");

            enviarCorreoNotificacion(asignacion);

            if (Boolean.TRUE.equals(request.getEsEnvioWssp())) {

                whatsappService.enviarMensaje("51" + request.getNroCelular(),
                        request.getMensajeWssp());
                logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(
                        Constantes.MODULO_REASIGNACION, Constantes.ACCION_WHATSAPP,
                        "Reasignación, mensaje enviado a: 51" + request.getNroCelular(), "", "",
                        "");
            }


            enviarNotificacionFirebase(cuadrilla.getEncargado().getCorreoNotificacion(),
                "Reasignacion Orden", orden.getNumeroOrden(), cuadrilla.getNombreCuadrilla(),
                request.getEpsId());

            response.setMensaje("La reasignacion de la orden N° " + orden.getNumeroOrden()
                    + " fue asignada con éxito.");
        } else {
            response.setMensaje("La orden de trabajo no está asignada a una cuadrilla");
        }
        return response;
    }

    public void enviarCorreoNotificacion(OrdenTrabajoCuadrillaEntity ordenTrabajoCuadrillaEntity) {

        if (ordenTrabajoCuadrillaEntity.getOrdenTrabajo() == null
                || ordenTrabajoCuadrillaEntity.getOrdenTrabajo().getEps() == null
                || ordenTrabajoCuadrillaEntity.getOrdenTrabajo().getEps().getId() == null
                || ordenTrabajoCuadrillaEntity.getOrdenTrabajo().getNumeroOrden() == null
                || ordenTrabajoCuadrillaEntity.getCuadrilla().getEncargado() == null
                || ordenTrabajoCuadrillaEntity.getCuadrilla().getEncargado()
                        .getCorreoNotificacion() == null
                || ordenTrabajoCuadrillaEntity.getCuadrilla().getEncargado()
                        .getPrimerNombre() == null
                || ordenTrabajoCuadrillaEntity.getCuadrilla().getEncargado()
                        .getApellidoPaterno() == null
                || ordenTrabajoCuadrillaEntity.getCuadrilla().getNombreCuadrilla() == null
                || ordenTrabajoCuadrillaEntity.getCuadrilla().getTipoMovilidad() == null
                || ordenTrabajoCuadrillaEntity.getCuadrilla().getTipoMovilidad().getNombre() == null
                || ordenTrabajoCuadrillaEntity.getCuadrilla().getPlaca() == null
                || ordenTrabajoCuadrillaEntity.getCuadrilla().getPlaca().getCodigo() == null) {
            log.warn("No se encontro datos necesarios para enviar correo");
            return;
        }

        EmailRequestDTO emailRequest = new EmailRequestDTO();
        emailRequest.setEpsId(ordenTrabajoCuadrillaEntity.getOrdenTrabajo().getEps().getId());
        emailRequest.setTipoMensajeId(Constantes.TIPO_MENSAJE_ORDEN_TRABAJO);
        emailRequest.setTo(List.of(
                ordenTrabajoCuadrillaEntity.getCuadrilla().getEncargado().getCorreoNotificacion()));
        emailRequest.setCodigoPlantilla("ASIGNAR_ORDEN");

        Map<String, Object> variables = new HashMap<>();
        variables.put("nombre",
                ordenTrabajoCuadrillaEntity.getCuadrilla().getEncargado().getPrimerNombre() + " "
                        + ordenTrabajoCuadrillaEntity.getCuadrilla().getEncargado()
                                .getApellidoPaterno());
        variables.put("numeroOrden",
                ordenTrabajoCuadrillaEntity.getOrdenTrabajo().getNumeroOrden());
        variables.put("nombreCuadrilla",
                ordenTrabajoCuadrillaEntity.getCuadrilla().getNombreCuadrilla());
        variables.put("tipoMovilidad",
                ordenTrabajoCuadrillaEntity.getCuadrilla().getTipoMovilidad().getNombre());
        variables.put("numeroPlaca",
                ordenTrabajoCuadrillaEntity.getCuadrilla().getPlaca().getCodigo());

        emailRequest.setVariablesPlantilla(variables);
        emailService.enviarCorreo(emailRequest);
    }

    @Transactional
    public ReasignacionResponseDTO reasignacionOrdenesACuadrillaMasiva(
            ReasignacionRequestDTO request) {
        ReasignacionResponseDTO response = new ReasignacionResponseDTO();

        CuadrillaOrdenEntity cuadrilla = obtenerCuadrilla(request.getCuadrillaId());
        MaestroEstadoEntity nuevoEstado = obtenerNuevoEstado(cuadrilla.getEps().getId());

        List<OrdenTrabajoCuadrillaEntity> asignaciones =
                repository.findByOrdenTrabajo_IdIn(request.getOrdenesIds());

        List<String> ordenesReasignadas =
                reasignarOrdenes(asignaciones, cuadrilla, nuevoEstado, request);
        
        if(ordenesReasignadas.isEmpty()){
            throw new OrdenTrabajoException("Todas las ordenes pertenecen a la misma cuadrilla");
        }

        guardarCambios(asignaciones);

        registrarAuditoriaReasignacionMasiva(ordenesReasignadas, cuadrilla);

        enviarWhatsAppSiCorresponde(request);

        response.setMensaje("Reasignación exitosa");
        return response;
    }

    private CuadrillaOrdenEntity obtenerCuadrilla(Integer cuadrillaId) {
        return jpaCuadrillaRepository.findById(cuadrillaId)
                .orElseThrow(() -> new EntityNotFoundException("Cuadrilla no encontrada"));
    }

    private MaestroEstadoEntity obtenerNuevoEstado(Integer epsId) {
        return jpaMaestroEstadoRepository
                .findByCodigoAndIdentificadorAndEpsIdAndEsEliminadoFalse("0008", "O001", epsId)
                .orElseThrow(() -> new EntityNotFoundException("Estado Reasignado no encontrado"));
    }

    private List<String> reasignarOrdenes(List<OrdenTrabajoCuadrillaEntity> asignaciones,
            CuadrillaOrdenEntity cuadrilla, MaestroEstadoEntity nuevoEstado,
            ReasignacionRequestDTO request) {
        List<String> ordenesReasignadas = new ArrayList<>();
        
        asignaciones.forEach(asignacion -> {
            if (Objects.equals(asignacion.getCuadrilla().getId(), request.getCuadrillaId())) {
                return;
            }

            actualizarAsignacion(asignacion, cuadrilla, request);
            MaestroEstadoEntity estadoAnterior = asignacion.getOrdenTrabajo().getEstadoOrdenTrabajo();
            OrdenTrabajoEntity orden =
                    actualizarOrden(asignacion.getOrdenTrabajo(), cuadrilla, nuevoEstado);

            registrarHistorial(orden, cuadrilla, estadoAnterior);
            registrarAuditoriaOrden(orden);

            if (cuadrilla.getEncargado() != null
                    && cuadrilla.getEncargado().getCorreoNotificacion() != null) {
                enviarNotificacionFirebase(cuadrilla.getEncargado().getCorreoNotificacion(),
                        "Reasignacion Orden", orden.getNumeroOrden(),
                        cuadrilla.getNombreCuadrilla(), asignacion.getCuadrilla().getEps().getId());
            }
            

            ordenesReasignadas.add(orden.getNumeroOrden());
        });

        return ordenesReasignadas;
    }

    private void actualizarAsignacion(OrdenTrabajoCuadrillaEntity asignacion,
            CuadrillaOrdenEntity cuadrilla, ReasignacionRequestDTO request) {
        asignacion.setCuadrilla(cuadrilla);
        asignacion.setFechaProgramacion(request.getFechaProgramacion());
    }

    private OrdenTrabajoEntity actualizarOrden(OrdenTrabajoEntity orden,
            CuadrillaOrdenEntity cuadrilla, MaestroEstadoEntity nuevoEstado) {
        orden.setSupervisor(cuadrilla.getEncargado());
        orden.setEstadoOrdenTrabajo(nuevoEstado);
        return orden;
    }

    private void registrarHistorial(OrdenTrabajoEntity orden, CuadrillaOrdenEntity cuadrilla,
            MaestroEstadoEntity estadoAnterior) {
        HistorialEstadoOrdenTrabajoEntity historial = new HistorialEstadoOrdenTrabajoEntity();
        historial.setOrdenTrabajo(orden);
        historial.setEstadoOrdenAnterior(estadoAnterior);
        historial.setEstadoOrdenNuevo(orden.getEstadoOrdenTrabajo());
        historial.setMotivo(orden.getEstadoOrdenTrabajo().getDescripcion());
        historial.setCuadrilla(cuadrilla);
        historial.setLatitud(orden.getLatitud());
        historial.setLongitud(orden.getLongitud());
        historial.setFechaCreacion(LocalDateTime.now());
        jpaHistorialEstadoOrdentrabajo.save(historial);
    }

    private void registrarAuditoriaOrden(OrdenTrabajoEntity orden) {
        logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(Constantes.MODULO_REASIGNACION,
                Constantes.ACCION_ACTUALIZACION,
                "Reasignación de orden Nro: " + orden.getNumeroOrden() + " , cambia estado: "
                        + orden.getEstadoOrdenTrabajo().getDescripcion(),
                "", "", "");
    }

    private void guardarCambios(List<OrdenTrabajoCuadrillaEntity> asignaciones) {
        repository.saveAll(asignaciones);
        List<OrdenTrabajoEntity> ordenes =
                asignaciones.stream().map(OrdenTrabajoCuadrillaEntity::getOrdenTrabajo).toList();
        jpaOrdenTrabajoRepository.saveAll(ordenes);
    }

    private void registrarAuditoriaReasignacionMasiva(List<String> ordenesReasignadas,
            CuadrillaOrdenEntity cuadrilla) {
        logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(Constantes.MODULO_REASIGNACION,
                Constantes.ACCION_ACTUALIZACION,
                "Reasignación masiva de órdenes Nro: " + String.join(", ", ordenesReasignadas)
                        + TEXTO_A_CUADRILLA + cuadrilla.getNombreCuadrilla(),
                "", "", "");
    }

    private void enviarWhatsAppSiCorresponde(ReasignacionRequestDTO request) {
        if (Boolean.TRUE.equals(request.getEsEnvioWssp())) {
            try {
                whatsappService.enviarMensaje("51" + request.getNroCelular(),
                        request.getMensajeWssp());
                logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(
                        Constantes.MODULO_REASIGNACION, Constantes.ACCION_WHATSAPP,
                        "Reasignación, mensaje enviado a: 51" + request.getNroCelular(), "", "",
                        "");
            } catch (Exception e) {
                log.warn(Constantes.MENSAJE_WHATSAPP_NO_ENVIADO, e.getMessage());
            }
        }
    }


    public OrdenTrabajoCuadrillaResponseDTO obtenerOrdenTrabajoCuadrilla(Integer ordenTrabajoId) {
        OrdenTrabajoCuadrillaEntity entity =
                repository.findByOrdenTrabajo_IdAndEsEliminadoFalse(ordenTrabajoId);
        if (entity == null) {
            return null; // O lanzar una excepción si prefieres
        }
        return new OrdenTrabajoCuadrillaResponseDTO(entity.getOrdenTrabajo().getId(),
                entity.getCuadrilla().getId(), entity.getInformacionComplementaria(),
                entity.getEsEnvioWssp(), entity.getNroCelular(), entity.getFormatoId(),
                entity.getMensajeWssp(), entity.getFechaProgramacion());
    }

    public void guardarAdjuntos(MultipartFile archivo, OrdenTrabajoCuadrillaEntity ordenEntity) {
        int correlativo =
                jpaAdjuntoRepository.countByOrdenAndCuadrilla(ordenEntity.getOrdenTrabajo().getId(),
                        ordenEntity.getCuadrilla().getId()) + 1;
        OrdenTrabajoEntity ordenT =
                jpaOrdenTrabajoRepository.findById(ordenEntity.getOrdenTrabajo().getId())
                        .orElseThrow(() -> new AdjuntoOrdenTrabajoCuadrillaException(
                                "Orden de trabajo no encontrada"));
        try {
            String originalFilename = archivo.getOriginalFilename();
            String extension = Objects.requireNonNull(originalFilename)
                    .substring(originalFilename.lastIndexOf('.') + 1);
            int year = LocalDateTime.now().getYear();
            String nombreFinal = String.format("%d%05d%04d.%s", year, ordenEntity.getId(),
                    correlativo, extension);

            if (archivo == null || archivo.isEmpty()) {
                throw new CuadrillaException(
                        "Archivo vacío o nulo: " + archivo.getOriginalFilename());
            }
            ftpService.uploadFile(ordenFtpPath, nombreFinal, archivo.getInputStream());

            var adjunto = new AdjuntoCuadrilla();
            adjunto.setCuadrillaId(ordenEntity.getCuadrilla().getId());
            adjunto.setFormato(extension);
            adjunto.setNombreArchivo(nombreFinal);

            AdjuntoOrdenTrabajoCuadrillaEntity entity = new AdjuntoOrdenTrabajoCuadrillaEntity();
            entity.setNombreOriginalArchivo(originalFilename);
            entity.setArchivo(nombreFinal);
            entity.setFormato(extension);
            entity.setFechaCreacion(LocalDateTime.now());
            entity.setOrdenTrabajo(ordenT);
            entity.setCuadrilla(ordenEntity.getCuadrilla());
            entity.setCorrelativo(correlativo);
            entity.setEsFilePadron(true);
            jpaAdjuntoRepository.save(entity);

        } catch (IOException e) {
            log.error("Error subiendo archivo '{}' al FTP", archivo.getOriginalFilename(), e);
            throw new CuadrillaException("Error al subir imagen: " + archivo.getOriginalFilename(),
                    e);
        }

    }

    private void enviarNotificacionFirebase(String correo, String titulo, String nroOrden, String cuadrillaNombre, Integer epsId){
        NotificationRequest notificacionRequest = new NotificationRequest();
        notificacionRequest.setUserEmail(correo);
        notificacionRequest.setTitle(titulo);
        notificacionRequest.setBody(TEXTO_ORDEN + nroOrden + TEXTO_ASIGNADO_A_CUADRILLA
            + cuadrillaNombre);
        notificacionRequest.setEpsId(epsId);
        firebaseMessagingService.enviarNotificacion(notificacionRequest);
    }
}
