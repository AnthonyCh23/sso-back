package org.core.otass.application.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.core.otass.application.dto.ArchivoAdjuntoResponseDTO;
import org.core.otass.application.dto.EmailRequestDTO;
import org.core.otass.application.dto.FormularioOrdenTrabajoDTO;
import org.core.otass.application.dto.HistorialEstadoOrdenResponseDTO;
import org.core.otass.application.dto.ListarOrdenRequestDTO;
import org.core.otass.application.dto.MessageDTO;
import org.core.otass.application.dto.OrdenListadoDTO;
import org.core.otass.application.dto.OrdenTrabajoCancelarRequestDTO;
import org.core.otass.application.dto.OrdenTrabajoCerrarRequestDTO;
import org.core.otass.application.dto.OrdenTrabajoColorRangoDTO;
import org.core.otass.application.dto.OrdenTrabajoDTO;
import org.core.otass.application.dto.OrdenTrabajoFiltroDTO;
import org.core.otass.application.dto.OrdenTrabajoListadoDTO;
import org.core.otass.application.dto.OrdenTrabajoMovilDTO;
import org.core.otass.application.dto.RegistrarOrdenTrabajoDTO;
import org.core.otass.application.dto.eventos.CuadrillaEventoResponseDTO;
import org.core.otass.application.dto.ordenes.OrdenTrabajoCerrarAppRequestDTO;
import org.core.otass.application.dto.ordenes.OrdenTrabajoReferenciaDTO;
import org.core.otass.application.dto.ordenes.OrdenTrabajoToAnexosDTO;
import org.core.otass.application.dto.reportes.AnexosRequestDTO;
import org.core.otass.application.dto.reportes.ReporteGeneradoDTO;
import org.core.otass.application.dto.valorizacion.ValorOrdenDetalleProjection;
import org.core.otass.application.util.Constantes;
import org.core.otass.application.util.ConversionHora;
import org.core.otass.application.util.InMemoryMultipartFile;
import org.core.otass.application.util.LogAuditoriaJson;
import org.core.otass.domain.exception.CuadrillaException;
import org.core.otass.domain.exception.MovimientoAlmacenException;
import org.core.otass.domain.exception.OrdenTrabajoException;
import org.core.otass.infrastructure.config.security.JwtAuthenticatedUser;
import org.core.otass.infrastructure.persistence.entity.AdjuntoHistorialEventoOrdenTrabajoEntity;
import org.core.otass.infrastructure.persistence.entity.CargoEntity;
import org.core.otass.infrastructure.persistence.entity.ColorEntity;
import org.core.otass.infrastructure.persistence.entity.CorrelativoEntity;
import org.core.otass.infrastructure.persistence.entity.EpsEntity;
import org.core.otass.infrastructure.persistence.entity.HistorialEstadoOrdenTrabajoEntity;
import org.core.otass.infrastructure.persistence.entity.MaestroEstadoEntity;
import org.core.otass.infrastructure.persistence.entity.MaestroTipoEntity;
import org.core.otass.infrastructure.persistence.entity.OrdenTrabajoCuadrillaEntity;
import org.core.otass.infrastructure.persistence.entity.OrdenTrabajoEntity;
import org.core.otass.infrastructure.persistence.entity.PersonalEntity;
import org.core.otass.infrastructure.persistence.entity.ServicioEntity;
import org.core.otass.infrastructure.persistence.entity.TipoServicioEntity;
import org.core.otass.infrastructure.persistence.entity.UbigeoEntity;
import org.core.otass.infrastructure.persistence.entity.UsuarioEntity;
import org.core.otass.infrastructure.persistence.entity.ValorOrdenTrabajoDetalleEntity;
import org.core.otass.infrastructure.persistence.entity.ValorOrdenTrabajoEntity;
import org.core.otass.infrastructure.persistence.repository.JpaAdjuntoHistorialEventoOrdenTrabajoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaCorrelativoRepositorio;
import org.core.otass.infrastructure.persistence.repository.JpaEpsRepository;
import org.core.otass.infrastructure.persistence.repository.JpaFormularioOrdenTrabajoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaHistorialEstadoOrdentrabajo;
import org.core.otass.infrastructure.persistence.repository.JpaHistorialEventoOrdenTrabajoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroEstadoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroTipoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaOrdenTrabajoColorRangoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaOrdenTrabajoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaPersonalRepository;
import org.core.otass.infrastructure.persistence.repository.JpaServicioRepository;
import org.core.otass.infrastructure.persistence.repository.JpaTipoServicioRepository;
import org.core.otass.infrastructure.persistence.repository.JpaUbigeoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaUsuarioRepository;
import org.core.otass.infrastructure.persistence.repository.JpaValorOrdenTrabajoDetalleRepository;
import org.core.otass.infrastructure.persistence.repository.JpaValorOrdenTrabajoRepository;
import org.core.otass.infrastructure.persistence.specification.OrdenTrabajoSpecification;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrdenTrabajoService {

    private final JpaValorOrdenTrabajoRepository jpaValorOrdenTrabajoRepository;
    private final JpaValorOrdenTrabajoDetalleRepository jpaValorOrdenTrabajoDetalleRepository;

    private final JpaHistorialEstadoOrdentrabajo jpaHistorialEstadoOrdentrabajo;
    private final JpaOrdenTrabajoRepository jpaOrdenTrabajoRepository;
    private final JpaOrdenTrabajoColorRangoRepository ordenTrabajoColorRangoRepository;
    private final JpaMaestroTipoRepository jpaMaestroTipoRepository;
    private final JpaTipoServicioRepository jpaTipoServicioRepository;
    private final JpaMaestroEstadoRepository jpaMaestroEstadoRepository;
    private final JpaPersonalRepository jpaPersonalRepository;
    private final JpaUbigeoRepository jpaUbigeoRepository;
    private final JpaServicioRepository jpaServicioRepository;
    private final JpaEpsRepository jpaEpsRepository;
    private final JpaCorrelativoRepositorio jpaCorrelativoRepositorio;
    private final JpaFormularioOrdenTrabajoRepository jpaFormularioOrdenTrabajoRepository;
    private final EmailService emailService;
    private final LogAuditoriaAccionesService auditoriaService;
    private final FtpService ftpService;
    private final JpaHistorialEventoOrdenTrabajoRepository historialEventoRepository;
    private final JpaAdjuntoHistorialEventoOrdenTrabajoRepository adjuntoHistorialEventoRepository;
    private final ReporteService reporteService;
    private final JpaUsuarioRepository jpaUsuarioRepository;


    @Value("${ftp.evidencias.path}")
    private String ftpPathEvidencias;


    public List<OrdenListadoDTO> listarOrdenesTrabajoConFiltros(ListarOrdenRequestDTO request) {
        return jpaOrdenTrabajoRepository.obtenerListaOrdenesConFiltros(request);
    }

    public Page<OrdenListadoDTO> listarOrdenesTrabajoConFiltrosPaginado(ListarOrdenRequestDTO request) {

        Pageable pageable = PageRequest.of(request.getPagina() - 1, request.getTamanioPagina()); // Spring empieza en 0
        return jpaOrdenTrabajoRepository.obtenerListaOrdenesConFiltrosPaginado(request, pageable);
    }

    public Page<OrdenTrabajoListadoDTO> listarAsignacionOrdenesTrabajoConFiltros(OrdenTrabajoFiltroDTO filtroDTO) {
        Specification<OrdenTrabajoEntity> spec = OrdenTrabajoSpecification.filtrar(filtroDTO);

        Pageable pageable = PageRequest.of(
            filtroDTO.pagina() != null ? filtroDTO.pagina() - 1 : 0,
            filtroDTO.tamanioPagina() != null ? filtroDTO.tamanioPagina() : 10,
            Sort.by(Sort.Direction.DESC, "fechaCreacion")
        );

        Page<OrdenTrabajoEntity> page = jpaOrdenTrabajoRepository.findAll(spec, pageable);
        return page.map(this::fromEntityToDto);
    }

    public OrdenTrabajoListadoDTO fromEntityToDto(OrdenTrabajoEntity orden) {
            String nombreCuadrilla = null;
                  
        if (orden.getOrdenTrabajoCuadrilla() != null && !orden.getOrdenTrabajoCuadrilla().isEmpty()) {
            OrdenTrabajoCuadrillaEntity primeraCuadrilla = orden.getOrdenTrabajoCuadrilla().get(0);
            if (primeraCuadrilla.getCuadrilla() != null) {
                nombreCuadrilla = primeraCuadrilla.getCuadrilla().getNombreCuadrilla();
            }
        }
        String nombreSupervisor = Optional.ofNullable(orden.getSupervisor())
            .map(s -> String.format("%s %s %s %s",
                    defaultString(s.getPrimerNombre()),
                    defaultString(s.getSegundoNombre()),
                    defaultString(s.getApellidoPaterno()),
                    defaultString(s.getApellidoMaterno())))
            .orElse(null);

        String colorPrioridad = Optional.ofNullable(orden.getPrioridad())
            .map(MaestroTipoEntity::getColorId)
            .map(ColorEntity::getRgb)
            .orElse(null);

        return new OrdenTrabajoListadoDTO(
                orden.getId(),
                orden.getNumeroOrden(),
                Optional.ofNullable(orden.getTipoOrden()).map(MaestroTipoEntity::getNombre).orElse(null),
                Optional.ofNullable(orden.getEstadoOrdenTrabajo()).map(MaestroEstadoEntity::getNombre).orElse(null),
                orden.getDireccion(),
                nombreSupervisor,
                orden.getFechaCreacion(),
                orden.getFechaFinalizacion(),
                Optional.ofNullable(orden.getTipoServicio()).map(TipoServicioEntity::getNombre).orElse(null),
                orden.getDatosComplementariosDireccion(),
                Optional.ofNullable(orden.getEstadoOrdenTrabajo()).map(MaestroEstadoEntity::getColor).orElse(null),
                orden.getNumeroConexion(),
                Optional.ofNullable(orden.getServicio()).map(ServicioEntity::getNombre).orElse(null),
                Optional.ofNullable(orden.getPrioridad()).map(MaestroTipoEntity::getNombre).orElse(null),
                colorPrioridad,
                nombreCuadrilla
                );
    }

    private String defaultString(String value) {
        return value != null ? value : "";
    }

    @Transactional
    public String registrarOrden(RegistrarOrdenTrabajoDTO dto) {

        MaestroTipoEntity tipoOrden = jpaMaestroTipoRepository.findById(dto.getTipoOrdenId())
                .orElseThrow(() -> new EntityNotFoundException("Tipo de orden no encontrado"));

        MaestroEstadoEntity estadoOrden = jpaMaestroEstadoRepository.findByCodigoAndIdentificadorAndEpsIdAndEsEliminadoFalse(
            "0001", "O001", dto.getEpsId())
                .orElseThrow(() -> new EntityNotFoundException("Estado de orden no encontrado"));

        PersonalEntity supervisor = dto.getSupervisorId() != null
                ? jpaPersonalRepository.findById(dto.getSupervisorId()).orElse(null)
                : null;

        UbigeoEntity departamento = jpaUbigeoRepository.findById(dto.getDepartamento()).orElse(null);
        UbigeoEntity provincia = jpaUbigeoRepository.findById(dto.getProvincia()).orElse(null);
        UbigeoEntity distrito = jpaUbigeoRepository.findById(dto.getDistrito()).orElse(null);
        MaestroTipoEntity circuito = dto.getCircuitoId()!= null ? jpaMaestroTipoRepository.findById(dto.getCircuitoId()).orElse(null) : null;

        TipoServicioEntity tipoServicio = jpaTipoServicioRepository.findById(dto.getTipoServicioId())
                .orElseThrow(() -> new EntityNotFoundException("Tipo de Servicio de Mantenimiento no encontrado"));

        ServicioEntity servicio = jpaServicioRepository.findById(dto.getServicioId())
                .orElseThrow(() -> new EntityNotFoundException("Servicio de Mantenimiento no encontrado"));

        EpsEntity eps = jpaEpsRepository.findById(dto.getEpsId())
                .orElseThrow(() -> new EntityNotFoundException(Constantes.EPS_NO_ENCONTRADA_ID));

        MaestroTipoEntity prioridad = jpaMaestroTipoRepository.findById(dto.getPrioridad()).orElse(null);
        MaestroTipoEntity modalidadAtencion = dto.getModalidadAtencionId()!= null ? jpaMaestroTipoRepository.findById(dto.getModalidadAtencionId()).orElse(null) : null;

        UsuarioEntity usuarioCreacion = jpaUsuarioRepository.findById(dto.getUsuarioCreacionId()).orElse(null);

        OrdenTrabajoContext ctx = OrdenTrabajoContext.builder()
            .tipoOrden(tipoOrden)
            .estadoOrden(estadoOrden)
            .supervisor(supervisor)
            .departamento(departamento)
            .provincia(provincia)
            .distrito(distrito)
            .circuito(circuito)
            .tipoServicio(tipoServicio)
            .servicio(servicio)
            .eps(eps)
            .prioridad(prioridad)
            .modalidadAtencion(modalidadAtencion)
            .usuarioCreacion(usuarioCreacion)
            .build();

        OrdenTrabajoEntity entity = mapDtoToEntity(dto, ctx);

        OrdenTrabajoEntity ordenGuardado = jpaOrdenTrabajoRepository.save(entity);
        grabarEnHistorialEstado(ordenGuardado, estadoOrden, estadoOrden, Constantes.ORDEN_TRABAJO_CREACION);

        // Envío correo de notificación (no debe afectar el flujo si falla)
        envioCorreo(dto, supervisor, eps, ordenGuardado);
        
        String incidOrdn = "Registro de orden de trabajo";
        String codModulo = Constantes.MODULO_ORDENESTRABAJO;
        if (dto.getEsIncidente() != null && dto.getEsIncidente()) {
            incidOrdn = "Registro de incidencia";
            codModulo = Constantes.MODULO_INCIDENCIAS;
        }
        // Registrar auditoría de creación de orden de trabajo
        auditoriaService.registrarAuditoriaConTipoMaestro(
                codModulo,
                Constantes.ACCION_CREACION,
                incidOrdn + " N° " + ordenGuardado.getNumeroOrden(),
                incidOrdn + " N° " + ordenGuardado.getNumeroOrden(),
                "",
                "");

        // Retornar nuevo correlativo
        return ordenGuardado.getNumeroOrden();
    }

    public void envioCorreo(RegistrarOrdenTrabajoDTO dto, PersonalEntity supervisor, EpsEntity eps, OrdenTrabajoEntity ordenGuardado) {
        // Envío correo de notificación (no debe afectar el flujo si falla)
        if (dto.getCorreoNotificacion() != null || (supervisor != null && supervisor.getCorreoNotificacion() != null)) {
            // 1. Generar el reporte
            List<MultipartFile> adjuntos = generarReporteAnexoUnificado(ordenGuardado);

            // 2. Construir el email
            EmailRequestDTO emailRequest = new EmailRequestDTO();
            emailRequest.setAdjuntos(adjuntos);
            emailRequest.setEpsId(eps.getId());
            emailRequest.setTipoMensajeId(Constantes.TIPO_MENSAJE_ORDEN_TRABAJO);
            emailRequest.setTo(List.of(supervisor == null ? dto.getCorreoNotificacion() : supervisor.getCorreoNotificacion()));
            emailRequest.setCodigoPlantilla("REGISTRO_ORDEN");

            Map<String, Object> variables = new HashMap<>();

            String nombreCompleto = "";
            if (supervisor != null) {
                String primerNombre = supervisor.getPrimerNombre() != null ? supervisor.getPrimerNombre() : "";
                String apellidoPaterno = supervisor.getApellidoPaterno() != null ? supervisor.getApellidoPaterno() : "";
                nombreCompleto = primerNombre + " " + apellidoPaterno;
            }
            variables.put("nombre", nombreCompleto.trim());
            variables.put("numeroOrden", ordenGuardado.getNumeroOrden());
            variables.put("nombreCuadrilla", dto.getNombreCuadrilla());
            variables.put("tipoMovilidad", dto.getTipoMovilidad());
            variables.put("numeroPlaca", dto.getNumeroPlaca());

            emailRequest.setVariablesPlantilla(variables);
            emailService.enviarCorreo(emailRequest);
        }
    }

    @Transactional
    public void grabarEnHistorialEstado(OrdenTrabajoEntity orden, MaestroEstadoEntity estadoAnterior,
            MaestroEstadoEntity estadoActual, String motivo) {
        HistorialEstadoOrdenTrabajoEntity historial = new HistorialEstadoOrdenTrabajoEntity();
        historial.setOrdenTrabajo(orden);
        historial.setEstadoOrdenAnterior(estadoAnterior);
        historial.setEstadoOrdenNuevo(estadoActual);
        historial.setMotivo(motivo);
        historial.setFechaCreacion(LocalDateTime.now());
        historial.setLatitud(orden.getLatitud());
        historial.setLongitud(orden.getLongitud());
        jpaHistorialEstadoOrdentrabajo.save(historial);
    }

    public List<MultipartFile> generarReporteAnexoUnificado(OrdenTrabajoEntity ordenGuardado) {
        // 1. Construir el request para el reporte
        OrdenTrabajoToAnexosDTO dtoReporte = toAnexosDTO(ordenGuardado);

        AnexosRequestDTO request = new AnexosRequestDTO();
        request.setNumeroOrden(ordenGuardado.getNumeroOrden());
        request.setEpsId(ordenGuardado.getEps().getId());

        // 2. Generar el reporte
        ReporteGeneradoDTO reporteAnexo6 = null;
        ReporteGeneradoDTO reporteFormato1 = null;

        try {
            dtoReporte.setFormato("01");
            reporteAnexo6 = reporteService.generarReporteAnexoUnificado(request, dtoReporte);
            dtoReporte.setFormato("06");
            reporteFormato1 = reporteService.generarReporteAnexoUnificado(request, dtoReporte);
        } catch (Exception e) {
            log.warn("No se pudo generar el reporte para adjuntar: {}", e.getMessage(), e);
            return Collections.emptyList(); // retornar lista vacía si falla
        }

        // 3. Preparar lista de adjuntos
        List<MultipartFile> adjuntos = new ArrayList<>();
        if (reporteAnexo6 != null
                && reporteAnexo6.getContenido() != null
                && reporteAnexo6.getContenido().length > 0
                && reporteAnexo6.getNombreArchivo() != null
                && !reporteAnexo6.getNombreArchivo().isBlank()) {

            MultipartFile adjuntoAnexo6 = new InMemoryMultipartFile(
                    "file",
                    reporteAnexo6.getNombreArchivo(),
                    reporteAnexo6.getContenido()
            );
            adjuntos.add(adjuntoAnexo6);
        }

        if (reporteFormato1 != null
                && reporteFormato1.getContenido() != null
                && reporteFormato1.getContenido().length > 0
                && reporteFormato1.getNombreArchivo() != null
                && !reporteFormato1.getNombreArchivo().isBlank()) {

            MultipartFile adjuntoFormato1 = new InMemoryMultipartFile(
                    "file",
                    reporteFormato1.getNombreArchivo(),
                    reporteFormato1.getContenido()
            );
            adjuntos.add(adjuntoFormato1);
        }
        return adjuntos;
    }

    public OrdenTrabajoToAnexosDTO toAnexosDTO(OrdenTrabajoEntity entity) {
        if (entity == null) {
            return null;
        }

        String recepcionadoPor = null;
        if (entity.getUsuarioCreacion() != null) {
            recepcionadoPor = String.join(" ",
                    safe(entity.getUsuarioCreacion().getNombre()),
                    safe(entity.getUsuarioCreacion().getApellidoPaterno()),
                    safe(entity.getUsuarioCreacion().getApellidoMaterno())
            ).trim();
        }

        return new OrdenTrabajoToAnexosDTO(
                entity.getNumeroOrden(),
                entity.getEps().getId(),
                entity.getUsuarioReporta(),
                entity.getNumeroDocumento(),
                entity.getDatosComplementariosDireccion(),
                entity.getDistrito() != null ? entity.getDistrito().getNombre() : null,
                entity.getTelefonoResidencial(),
                entity.getCorreoNotificacion(),
                entity.getProvincia() != null ? entity.getProvincia().getNombre() : null,
                entity.getTelefonoCelular(),
                entity.getCircuito().getNombre(),
                entity.getNumeroConexion(),
                entity.getCliente(),
                entity.getFechaCreacion(),
                entity.getDescripcion(),
                entity.getTipoServicio() != null ? entity.getTipoServicio().getFormato() : null,
                entity.getServicio() != null ? entity.getServicio().getNombre() : null,
                entity.getModalidadAtencion() != null ? entity.getModalidadAtencion().getNombre() : null,
                entity.getNumeroMedidor(),
                recepcionadoPor
        );
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    public OrdenTrabajoDTO obtenerPorNumeroOrden(String numeroOrden, Integer epsId) {
        OrdenTrabajoDTO orden = jpaOrdenTrabajoRepository.findByNumeroOrden(numeroOrden, epsId);
        List<HistorialEstadoOrdenResponseDTO> listaHistorial = jpaHistorialEstadoOrdentrabajo
                .findHistorialByOrdenTrabajoId(orden.getNOrdenTrabajoId());
        orden.setListaHistorial(listaHistorial);

        List<FormularioOrdenTrabajoDTO> listaFormularios = jpaFormularioOrdenTrabajoRepository
                .findFormularioResponseByOrdenTrabajoId(orden.getNOrdenTrabajoId());
        orden.setListaFormularios(listaFormularios);

        List<CuadrillaEventoResponseDTO> eventos = historialEventoRepository
                .listarEventosPorOrdenTrabajo(orden.getNOrdenTrabajoId());
        
        // PADRE: si esta orden tiene un principal
        Optional<OrdenTrabajoEntity> padreOpt = jpaOrdenTrabajoRepository.findOrdenPrincipalById(orden.getNOrdenTrabajoId());
            padreOpt.ifPresent(padre -> {
                orden.setIdOrdenPrincipal(padre.getId());
                orden.setNumeroOrdenPrincipal(padre.getNumeroOrden());
            });
        
        // HIJAS: si esta orden es padre
        List<OrdenTrabajoReferenciaDTO> hijas = jpaOrdenTrabajoRepository
                .findOrdenesHijasByIdPadre(orden.getNOrdenTrabajoId());
        orden.setHijas(hijas);

        for (CuadrillaEventoResponseDTO evento : eventos) {
            List<AdjuntoHistorialEventoOrdenTrabajoEntity> adjuntos =
                    adjuntoHistorialEventoRepository.findByHistorialEvento_IdAndEsEliminadoFalse(evento.getHistorialEventoId());

            List<ArchivoAdjuntoResponseDTO> adjuntosDto = adjuntos.stream()
                .map(adj -> {
                    try {
                        ArchivoAdjuntoResponseDTO dto = new ArchivoAdjuntoResponseDTO();
                        dto.setNombreArchivo(adj.getArchivo());
                        dto.setNombreOriginalArchivo(adj.getArchivo());
                        dto.setId(adj.getId());
                        String base64 = ftpService.downloadFileAsBase64(ftpPathEvidencias, adj.getArchivo());
                        dto.setArchivoBase64(base64);
                        return dto;
                    } catch (IOException e) {
                        log.error("Error descargando adjunto '{}'", adj.getArchivo(), e);
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .toList();

            evento.setAdjuntos(adjuntosDto);
        }
        orden.setEventos(eventos);

        String ubicacionWkt = jpaOrdenTrabajoRepository.findUbicacionReferenciaWkt(orden.getNOrdenTrabajoId(), epsId);
        orden.setGUbicacionReferencia(ubicacionWkt);
        return orden;
    }

    public OrdenTrabajoMovilDTO obtenerPorNumeroOrdenMovil(String numeroOrden, Integer epsId) {
        OrdenTrabajoMovilDTO orden = jpaOrdenTrabajoRepository.findByNumeroOrdenMovil(numeroOrden, epsId);
        

        List<CuadrillaEventoResponseDTO> eventos = historialEventoRepository
                .listarEventosPorOrdenTrabajo(orden.getNOrdenTrabajoId());

        for (CuadrillaEventoResponseDTO evento : eventos) {
            List<AdjuntoHistorialEventoOrdenTrabajoEntity> adjuntos =
                    adjuntoHistorialEventoRepository.findByHistorialEvento_IdAndEsEliminadoFalse(evento.getHistorialEventoId());

            List<ArchivoAdjuntoResponseDTO> adjuntosDto = adjuntos.stream()
                .map(adj -> {
                    try {
                        ArchivoAdjuntoResponseDTO dto = new ArchivoAdjuntoResponseDTO();
                        dto.setNombreArchivo(adj.getArchivo());
                        dto.setNombreOriginalArchivo(adj.getArchivo());
                        dto.setId(adj.getId());
                        String base64 = ftpService.downloadFileAsBase64(ftpPathEvidencias, adj.getArchivo());
                        dto.setArchivoBase64(base64);
                        return dto;
                    } catch (IOException e) {
                        log.error("Error descargando adjunto '{}'", adj.getArchivo(), e);
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .toList();

            evento.setAdjuntos(adjuntosDto);
        }
        orden.setEventos(eventos);
        return orden;
    }

    public List<OrdenTrabajoColorRangoDTO> obtenerOrdenesColorRango(Integer epsId) {
        return ordenTrabajoColorRangoRepository.obtenerOrdenesColorRango(epsId).stream()
                .map(obj -> new OrdenTrabajoColorRangoDTO(
                        (Integer) obj[0],
                        (String) obj[1],
                        (String) obj[2],
                        (BigDecimal) obj[3],
                        (BigDecimal) obj[4],
                        (String) obj[5],
                        obj[6] instanceof Timestamp timestamp ? timestamp.toLocalDateTime() : (LocalDateTime) obj[6],
                        (Integer) obj[7],
                        (String) obj[8],
                        new ConversionHora((Integer) obj[7])))
                .toList();
    }

    public OrdenTrabajoEntity mapDtoToEntity(
        RegistrarOrdenTrabajoDTO dto,
        OrdenTrabajoContext ctx
    ) {
        OrdenTrabajoEntity entity = new OrdenTrabajoEntity();

        entity.setEps(ctx.getEps());

        CorrelativoEntity correlativo = jpaCorrelativoRepositorio.findByEps_IdAndTipo_CodigoAndTipo_IdentificadorAndTipo_EsEliminadoFalse(
            ctx.getEps().getId(), "0001", "6")
                .orElseThrow(() -> new EntityNotFoundException(Constantes.CORRELATIVO_NO_ENCONTRADO));
        long numeroActual = Long.parseLong(correlativo.getNumeroCorrelativo());
        long nuevoNumero = numeroActual + 1;
        correlativo.setNumeroCorrelativo(String.format("%012d", nuevoNumero)); // mantiene 12 dígitos
        entity.setNumeroOrden(correlativo.getNumeroCorrelativo());
        entity.setTipoOrden(ctx.getTipoOrden());
        entity.setEstadoOrdenTrabajo(ctx.getEstadoOrden());
        entity.setPrioridad(ctx.getPrioridad());
        entity.setEsIncidente(dto.getEsIncidente());
        entity.setSupervisor(ctx.getSupervisor());
        entity.setNumeroConexion(dto.getNumeroConexion());
        entity.setCliente(dto.getCliente());
        entity.setCircuitoCliente(dto.getCircuito());
        entity.setGrupoFacturacion(dto.getGrupoFacturacion());
        entity.setSituacionConexion(dto.getSituacionConexion());
        entity.setCondicionConexion(dto.getCondicionConexion());
        entity.setSaldoActual(dto.getSaldoActual());
        entity.setDireccion(dto.getDireccion());
        entity.setReferencia(dto.getReferencia());
        entity.setUsuarioReporta(dto.getUsuarioReporta());
        entity.setNumeroDocumento(dto.getNumeroDocumento());
        entity.setTelefonoResidencial(dto.getTelefonoResidencial());
        entity.setTelefonoCelular(dto.getTelefonoCelular());
        entity.setDepartamento(ctx.getDepartamento());
        entity.setProvincia(ctx.getProvincia());
        entity.setDistrito(ctx.getDistrito());
        entity.setCircuito(ctx.getCircuito());
        entity.setDatosComplementariosDireccion(dto.getDatosComplementariosDireccion());
        entity.setTipoServicio(ctx.getTipoServicio());
        entity.setServicio(ctx.getServicio());
        entity.setLatitud(dto.getLatitud());
        entity.setLongitud(dto.getLongitud());
        entity.setDescripcion(dto.getDescripcion());
        entity.setFechaInicio(dto.getFechaInicio());
        entity.setFechaFinalizacion(dto.getFechaFinalizacion());
        entity.setUsuarioCreacion(ctx.getUsuarioCreacion());
        entity.setUsuarioModificaId(dto.getUsuarioModificaId());
        entity.setEsEliminado(Optional.ofNullable(dto.getEsEliminado()).orElse(false));
        entity.setFechaCreacion(LocalDateTime.now());
        entity.setEsCorreoNotificacion(Optional.ofNullable(dto.getEsCorreoNotificacion()).orElse(false));
        entity.setCorreoNotificacion(dto.getCorreoNotificacion());
        entity.setModalidadAtencion(ctx.getModalidadAtencion());
        entity.setNumeroMedidor(dto.getNumeroMedidor());
        return entity;
    }

    public MessageDTO cancelarOrdenTrabajo(OrdenTrabajoCancelarRequestDTO request) {
        Integer estadoAnulacionId = obtenerEstadoOrden(request.getEpsId(), Constantes.CODIGO_ESTADO_CANCELADO);
        if (estadoAnulacionId == 0) {
            return new MessageDTO(
                    "No se puede cancelar la orden de trabajo, estado de cancelación no definido para la EPS.");
        }
        MaestroTipoEntity motivoCancelacion = jpaMaestroTipoRepository.findById(request.getMotivoCancelacionId())
		    .orElseThrow(() -> new OrdenTrabajoException("Motivo de cancelación no encontrado."));

        OrdenTrabajoEntity orden = Optional.ofNullable(
            jpaOrdenTrabajoRepository.findByIdAndEps_IdAndEsEliminadoFalse(
                request.getOrdenTrabajoId(), request.getEpsId())
            ).orElseThrow(() -> new OrdenTrabajoException("Orden de trabajo no encontrada o no pertenece a la EPS especificada."));

        MaestroEstadoEntity estadoAnterior = orden.getEstadoOrdenTrabajo();
        MaestroEstadoEntity estadoActual = jpaMaestroEstadoRepository.findByIdAndEsEliminadoFalse(estadoAnulacionId)
                .orElseThrow(() -> new OrdenTrabajoException(Constantes.ESTADO_NO_ENCONTRADO));

        List<String> campos = List.of(Constantes.LABEL_NOMBRE);

        // JSON con valor anterior (solo los campos que cambian)
        String valorAnteriorJson = LogAuditoriaJson.extraerCamposComoJson(estadoAnterior, campos);

        String ubicacionReferencia = jpaOrdenTrabajoRepository.findUbicacionReferenciaWkt(request.getOrdenTrabajoId(),
                request.getEpsId());
        orden.setUbicacionReferencia(ubicacionReferencia);
        orden.setEstadoOrdenTrabajo(estadoActual);
        orden.setMotivoCancelacion(motivoCancelacion);
        orden.setMotivoCancelacionTexto(request.getMotivoCancelacion());
        orden.setFechaModificacion(LocalDateTime.now());
        orden.setUsuarioModificaId(request.getUsuarioCreacionId());
        jpaOrdenTrabajoRepository.save(orden);

        String valorNuevoJson = LogAuditoriaJson.extraerCamposComoJson(estadoActual, campos);

        auditoriaService.registrarAuditoriaConTipoMaestro(
                Constantes.MODULO_ASIGNACION,
                Constantes.ACCION_ACTUALIZACION,
                "Cancelación de orden nro " + orden.getNumeroOrden(),
                "",
                valorNuevoJson,
                valorAnteriorJson);

        // Grabar en el historial de estado
        grabarEnHistorialEstado(orden, estadoAnterior, estadoActual, Constantes.ORDEN_TRABAJO_ANULACION);

        String mensaje = "La cancelación de la orden N° " + orden.getNumeroOrden() + " fue realizada con éxito.";
        return new MessageDTO(mensaje);
    }

    public Integer obtenerEstadoOrden(Integer epsId, String codigoEstado) {
        Optional<MaestroEstadoEntity> estadoOrdenOpt = jpaMaestroEstadoRepository.findByCodigoAndIdentificadorAndEpsIdAndEsEliminadoFalse(
                codigoEstado, Constantes.IDENTIFICADOR_ESTADO_ORDENES, epsId);
        if (estadoOrdenOpt.isPresent()) {
            return estadoOrdenOpt.get().getId();
        } else {
            return 0;
        }
    }

    private boolean esEstadoPermitidoParaCierre(Integer epsId, Integer estadoActualId) {
        if (epsId == null || estadoActualId == null)
            return false;

        return (epsId.equals(Constantes.ID_EPS_ALN) && estadoActualId.equals(Constantes.ID_ESTADO_FINALIZADO_ALN)) ||
                (epsId.equals(Constantes.ID_EPS_SEDAPAR)
                        && estadoActualId.equals(Constantes.ID_ESTADO_FINALIZADO_SEDAPAR));
    }

    public MessageDTO cerrarOrdenTrabajo(OrdenTrabajoCerrarRequestDTO request) {
        OrdenTrabajoEntity orden = jpaOrdenTrabajoRepository
                .findByIdAndEps_IdAndEsEliminadoFalse(request.getOrdenTrabajoId(), request.getEpsId());
        if (orden == null) {
            return new MessageDTO("Orden de trabajo no encontrada o no pertenece a la EPS especificada.");
        }
        MaestroEstadoEntity estadoAnterior = orden.getEstadoOrdenTrabajo();
        Integer estadoCierreId = obtenerEstadoOrden(request.getEpsId(), Constantes.CODIGO_ESTADO_CERRADO);
        if (estadoCierreId == 0) {
            return new MessageDTO("No se puede cerrar la orden de trabajo, estado de cierre no definido para la EPS.");
        }
        Integer estadoActualId = estadoAnterior != null ? estadoAnterior.getId() : null;
        if (!esEstadoPermitidoParaCierre(request.getEpsId(), estadoActualId)) {
            return new MessageDTO("La orden no se encuentra en un estado válido para ser cerrada.");
        }
        MaestroEstadoEntity estadoActual = jpaMaestroEstadoRepository.findByIdAndEsEliminadoFalse(estadoCierreId)
                .orElseThrow(() -> new OrdenTrabajoException(Constantes.ESTADO_NO_ENCONTRADO));

        List<String> campos = List.of(Constantes.LABEL_NOMBRE);
        // JSON con valor anterior (solo los campos que cambian)
        String valorAnteriorJson = LogAuditoriaJson.extraerCamposComoJson(estadoAnterior, campos);

        String ubicacionReferencia = jpaOrdenTrabajoRepository.findUbicacionReferenciaWkt(request.getOrdenTrabajoId(),
                request.getEpsId());
        orden.setUbicacionReferencia(ubicacionReferencia);
        orden.setEstadoOrdenTrabajo(estadoActual);
        orden.setFechaModificacion(LocalDateTime.now());
        orden.setUsuarioModificaId(request.getUsuarioCreacionId());
        jpaOrdenTrabajoRepository.save(orden);

        String valorNuevoJson = LogAuditoriaJson.extraerCamposComoJson(estadoActual, campos);

        auditoriaService.registrarAuditoriaConTipoMaestro(
                Constantes.MODULO_CIERREMANUAL,
                Constantes.ACCION_ACTUALIZACION,
                "Cierre Administrativo Orden nro " + orden.getNumeroOrden(),
                "",
                valorNuevoJson,
                valorAnteriorJson);

        // Grabar en el historial de estado
        grabarEnHistorialEstado(orden, estadoAnterior, estadoActual, Constantes.ORDEN_TRABAJO_ANULACION);

        String mensaje = "La orden N° " + orden.getNumeroOrden() + " fue cerrada con éxito.";
        return new MessageDTO(mensaje);
    }

    @Transactional
    public ResponseEntity<?> actualizarEstadoOrdenTrabajoApp(String model, List<MultipartFile> firmas) {
        List<OrdenTrabajoCerrarAppRequestDTO> request = parsearJson(model);
        if (request.isEmpty()) {
            return ResponseEntity.badRequest()
                .body(new MessageDTO("Error al procesar el JSON de cambio de estado de orden"));
        }
        
        List<String> ordenesProcesadas = new ArrayList<>();
        for (OrdenTrabajoCerrarAppRequestDTO ordenProcesar : request) {
            ResponseEntity<?> resultado = procesarFinalizarOrden(ordenProcesar, ordenesProcesadas);
            if (resultado != null) {
                return resultado;
            }
        }

        subirFirmas(firmas);

        for (OrdenTrabajoCerrarAppRequestDTO orden : request) {
            if ("0006".equals(orden.getCodigoEstado())) {
                try {
                    // Generar valoración de ordenes al cerrar
                    OrdenTrabajoCerrarRequestDTO objOrdenTrabajoGenerarValoracion = new OrdenTrabajoCerrarRequestDTO();
                    objOrdenTrabajoGenerarValoracion.setEpsId(orden.getEpsId());
                    objOrdenTrabajoGenerarValoracion.setOrdenTrabajoId(orden.getOrdenTrabajoId());
                    objOrdenTrabajoGenerarValoracion.setUsuarioCreacionId(orden.getUsuarioCreacionId());
                    
                    insertarValoracionOrdenTrabajo(objOrdenTrabajoGenerarValoracion);
                    } catch (Exception e) {
                        log.error("Error procesando la orden ID " + orden.getOrdenTrabajoId() + ": " + e.getMessage(), e);
                    }
            }
        }

        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put(Constantes.MENSAJE_LABEL, "Órdenes procesadas correctamente");
        responseBody.put("ordenesProcesadas", ordenesProcesadas);
        return ResponseEntity.ok(responseBody);
    }

    //Insertar Valoración
    public void insertarValoracionOrdenTrabajo(OrdenTrabajoCerrarRequestDTO request) {
                
        OrdenTrabajoEntity orden = jpaOrdenTrabajoRepository
                .findByIdAndEps_IdAndEsEliminadoFalse(request.getOrdenTrabajoId(), request.getEpsId());
        
        //Obtengo la Tecnico Encargado
        List<ValorOrdenDetalleProjection> lstTecnicoEncargado = 
                jpaOrdenTrabajoRepository.obtenerTenicos(request.getEpsId(), request.getOrdenTrabajoId());
        //Obtengo Miembros
        List<ValorOrdenDetalleProjection> lstMiembros = 
                jpaOrdenTrabajoRepository.obtenerMiembros(request.getEpsId(), request.getOrdenTrabajoId());

        // Unir ambas listas
        List<ValorOrdenDetalleProjection> lstFinal = new ArrayList<>();
        lstFinal.addAll(lstTecnicoEncargado);
        lstFinal.addAll(lstMiembros);

        // Calcular monto total de RECURSOS HUMANOS
        Double montoTotal = lstFinal.stream()
        .map(ValorOrdenDetalleProjection::getNTotal) // obtiene el Double
        .filter(Objects::nonNull) 
        .reduce(0.0, Double::sum);

        //INSERTO CABECERA ValorOrdenTrabajo
        EpsEntity eps = new EpsEntity();
        eps.setId(request.getEpsId());

        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setId(request.getUsuarioCreacionId());

        ValorOrdenTrabajoEntity cabecera = new ValorOrdenTrabajoEntity();
        cabecera.setEps(eps);
        cabecera.setOrdenTrabajo(orden);
        cabecera.setCostoRH(montoTotal);      // RH = la suma de nTotal
        cabecera.setCostoRQ(0.0); // por ahora fijo en 0
        cabecera.setCostoMT(0.0); // por ahora fijo en 0
        cabecera.setTotal(montoTotal);
        cabecera.setUsuarioRegistra(usuario);
        cabecera.setUsuarioModifica(usuario);
        cabecera.setFechaCreacion(LocalDateTime.now());
        cabecera.setFechaModificacion(LocalDateTime.now());

        ValorOrdenTrabajoEntity saved = jpaValorOrdenTrabajoRepository.save(cabecera);

        Integer valorOrdenId = saved.getId();

        //INSERTO DETALLE ValorOrdenTrabajoDetalle

        // Recorremos la lista final
        for (ValorOrdenDetalleProjection item : lstFinal) {
            
            ValorOrdenTrabajoDetalleEntity detalle = new ValorOrdenTrabajoDetalleEntity();

            ValorOrdenTrabajoEntity valorOrden = new ValorOrdenTrabajoEntity();
            valorOrden.setId(valorOrdenId);
            detalle.setValorOrden(valorOrden);
            MaestroTipoEntity maestroTipo = new MaestroTipoEntity();
            maestroTipo.setId(item.getNTipoValor());
            detalle.setTipoValor(maestroTipo); 
            PersonalEntity personal = new PersonalEntity();
            personal.setId(item.getNPersonalId());
            detalle.setPersonal(personal);

            CargoEntity cargo = new CargoEntity();
            cargo.setId(item.getNCargoId());
            detalle.setCargo(cargo);

            //nMaterialId
            detalle.setValorMedida(item.getNValorMedida());
            detalle.setSufijo(item.getCSufijo());
            detalle.setCosto(item.getNCosto());
            detalle.setTotal(item.getNTotal());     
            detalle.setEsEliminado(false);

            detalle.setUsuarioRegistra(usuario);
            detalle.setUsuarioModifica(usuario);
            detalle.setFechaCreacion(LocalDateTime.now());
            detalle.setFechaModificacion(LocalDateTime.now());

            // Guardamos el detalle
            jpaValorOrdenTrabajoDetalleRepository.save(detalle);
        }

    }

    private List<OrdenTrabajoCerrarAppRequestDTO> parsearJson(String model) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.readValue(model, new TypeReference<>() {});
        } catch (Exception e) {
            log.warn("Error al parsear JSON de cierre de orden: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private ResponseEntity<?> procesarFinalizarOrden(OrdenTrabajoCerrarAppRequestDTO ordenProcesar, List<String> ordenesProcesadas) {
        OrdenTrabajoEntity orden = jpaOrdenTrabajoRepository
            .findByIdAndEps_IdAndEsEliminadoFalse(ordenProcesar.getOrdenTrabajoId(), ordenProcesar.getEpsId());

        if (orden == null) {
            return ResponseEntity.ok()
                .body(new MessageDTO("Orden de trabajo no encontrada o no pertenece a la EPS especificada"));
        }

        MaestroEstadoEntity estadoAnterior = orden.getEstadoOrdenTrabajo();
        Integer estadoProcesoId = obtenerEstadoOrden(ordenProcesar.getEpsId(), ordenProcesar.getCodigoEstado());
        if (estadoProcesoId == 0) {
            return ResponseEntity.ok()
                .body(new MessageDTO("No se puede modificar el estado de la orden de trabajo, estado no definido para la EPS"));
        }
        MaestroEstadoEntity estadoActual = jpaMaestroEstadoRepository.findByIdAndEsEliminadoFalse(estadoProcesoId)
            .orElseThrow(() -> new OrdenTrabajoException(Constantes.ESTADO_NO_ENCONTRADO));

        Integer estadoActualId = estadoAnterior != null ? estadoAnterior.getId() : null;
        if (estadoProcesoId.equals(estadoActualId)) {
            return ResponseEntity.ok()
                .body(new MessageDTO("La orden ya se encuentra en el estado " + estadoActual.getNombre()));
        }

        actualizarOrdenTrabajo(orden, ordenProcesar, estadoActual);
        registrarAuditoria(orden, estadoAnterior, estadoActual);
        grabarEnHistorialEstado(orden, estadoAnterior, estadoActual, Constantes.ORDEN_TRABAJO_ACTUALIZACION);

        ordenesProcesadas.add(orden.getNumeroOrden());
        return null;
    }

    private void actualizarOrdenTrabajo(OrdenTrabajoEntity orden, OrdenTrabajoCerrarAppRequestDTO ordenCerrar, MaestroEstadoEntity estadoActual) {
        String ubicacionReferencia = jpaOrdenTrabajoRepository.findUbicacionReferenciaWkt(
            ordenCerrar.getOrdenTrabajoId(), ordenCerrar.getEpsId());

        orden.setUbicacionReferencia(ubicacionReferencia);
        orden.setEstadoOrdenTrabajo(estadoActual);
        orden.setFechaModificacion(LocalDateTime.now());
        orden.setUsuarioModificaId(ordenCerrar.getUsuarioCreacionId());
        orden.setTieneFirma(ordenCerrar.getTieneFirma());
        if (estadoActual.getCodigo().equals(Constantes.CODIGO_ESTADO_FINALIZADO)) {
            orden.setComentarioCierre(ordenCerrar.getComentarioCierre());
        }

        jpaOrdenTrabajoRepository.save(orden);
    }

    private void registrarAuditoria(OrdenTrabajoEntity orden, MaestroEstadoEntity estadoAnterior, MaestroEstadoEntity estadoActual) {
        List<String> campos = List.of(Constantes.LABEL_NOMBRE);
        String valorAnteriorJson = LogAuditoriaJson.extraerCamposComoJson(estadoAnterior, campos);
        String valorNuevoJson = LogAuditoriaJson.extraerCamposComoJson(estadoActual, campos);

        auditoriaService.registrarAuditoriaConTipoMaestro(
            Constantes.MODULO_CIERREMANUAL,
            Constantes.ACCION_ACTUALIZACION,
            "Cierre Operativo orden nro " + orden.getNumeroOrden(),
            "",
            valorNuevoJson,
            valorAnteriorJson
        );
    }

    private void subirFirmas(List<MultipartFile> firmas) {
        if (firmas == null || firmas.isEmpty()) return;

        for (MultipartFile firma : firmas) {
            try {
                String originalFilename = firma.getOriginalFilename();
                if (originalFilename == null || !originalFilename.contains(".")) {
                    throw new CuadrillaException("Nombre de archivo no válido: " + originalFilename);
                }

                String extension = originalFilename.substring(originalFilename.lastIndexOf('.') + 1);
                String baseName = originalFilename.substring(0, originalFilename.lastIndexOf('.'));
                String nombreFinal = String.format("%s_FIRMA.%s", baseName, extension);

                ftpService.uploadFile(ftpPathEvidencias, nombreFinal, firma.getInputStream());
            } catch (IOException e) {
                throw new CuadrillaException("Error al subir imagen: " + firma.getOriginalFilename(), e);
            }
        }
    }

    public List<OrdenTrabajoReferenciaDTO> buscarCandidatasParaAsignar(String valor, Integer idPrincipal) {
        Integer usuarioId = JwtAuthenticatedUser.getIdUsuario();
        Integer epsId = jpaUsuarioRepository.obtenerEpsIdPorUsuarioId(usuarioId)
            .orElseThrow(() -> new MovimientoAlmacenException(Constantes.EPS_NO_ENCONTRADA_ID));
        EpsEntity eps = jpaEpsRepository.findById(epsId)
                .orElseThrow(() -> new EntityNotFoundException(Constantes.EPS_NO_ENCONTRADA_ID));
        if (!Constantes.CODIGO_EPS_ALN.equals(eps.getCodigo())) {
            throw new OrdenTrabajoException("La funcionalidad solo está disponible para la EPS ALN");
        }
        return jpaOrdenTrabajoRepository.findCandidatasParaAsignar(valor, idPrincipal, epsId);
    }

    @Transactional
    public void asignarOrdenHija(Integer idPrincipal, Integer idHija) {
        Integer usuarioId = JwtAuthenticatedUser.getIdUsuario();
        OrdenTrabajoEntity principal = jpaOrdenTrabajoRepository.findById(idPrincipal)
                .orElseThrow(() -> new OrdenTrabajoException("Orden principal no encontrada"));

        OrdenTrabajoEntity hija = jpaOrdenTrabajoRepository.findById(idHija)
                .orElseThrow(() -> new OrdenTrabajoException("Orden hija no encontrada"));

        // Evitar asignar la misma orden como hija de sí misma
        if (principal.getId().equals(hija.getId())) {
            throw new OrdenTrabajoException("Una orden no puede ser hija de sí misma.");
        }
        
        List<String> campos = List.of(Constantes.LABEL_ORDEN_PRINCIPAL);
        // JSON con valor anterior (solo los campos que cambian)
        String valorAnteriorJson = LogAuditoriaJson.extraerCamposComoJson("", campos);

        // Asignar la relación
        hija.setOrdenPrincipal(principal);
        hija.setUsuarioModificaId(usuarioId);
        hija.setFechaModificacion(LocalDateTime.now());

        // Guardar cambios
        jpaOrdenTrabajoRepository.save(hija);

        String valorNuevoJson = LogAuditoriaJson.extraerCamposComoJson(principal.getNumeroOrden(), campos);

        auditoriaService.registrarAuditoriaConTipoMaestro(
                Constantes.MODULO_CIERREMANUAL,
                Constantes.ACCION_ACTUALIZACION,
                "Referencia de orden nro " + principal.getNumeroOrden(),
                "",
                valorNuevoJson,
                valorAnteriorJson);
    }

    @Transactional
    public void desasignarOrdenHija(Integer idHija) {
        Integer usuarioId = JwtAuthenticatedUser.getIdUsuario();
        OrdenTrabajoEntity hija = jpaOrdenTrabajoRepository.findById(idHija)
                .orElseThrow(() -> new OrdenTrabajoException("Orden hija no encontrada"));

        if (hija.getOrdenPrincipal() == null) {
            throw new OrdenTrabajoException("La orden no tiene una orden principal asignada.");
        }

        List<String> campos = List.of(Constantes.LABEL_ORDEN_PRINCIPAL);
        // JSON con valor anterior (solo los campos que cambian)
        String valorAnteriorJson = LogAuditoriaJson.extraerCamposComoJson(
                hija.getOrdenPrincipal().getNumeroOrden(), campos);

        // Remover la relación
        hija.setOrdenPrincipal(null);
        hija.setUsuarioModificaId(usuarioId);
        hija.setFechaModificacion(LocalDateTime.now());

        // Guardar cambios
        jpaOrdenTrabajoRepository.save(hija);

        String valorNuevoJson = LogAuditoriaJson.extraerCamposComoJson("", campos);

        auditoriaService.registrarAuditoriaConTipoMaestro(
                Constantes.MODULO_CIERREMANUAL,
                Constantes.ACCION_ACTUALIZACION,
                "Referencia de orden nro " + hija.getNumeroOrden(),
                "",
                valorNuevoJson,
                valorAnteriorJson);
    }

}
