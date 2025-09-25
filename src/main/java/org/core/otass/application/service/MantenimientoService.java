package org.core.otass.application.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.core.otass.application.dto.OrdenTrabajoCuadrillaRequestDTO;
import org.core.otass.application.dto.RegistrarOrdenTrabajoDTO;
import org.core.otass.application.dto.UbigeoDetalleDTO;
import org.core.otass.application.dto.mantenimiento.ActividadDTO;
import org.core.otass.application.dto.mantenimiento.FiltroProgramacionRequestDTO;
import org.core.otass.application.dto.mantenimiento.ListarCalendarioMantenimientoDTO;
import org.core.otass.application.dto.mantenimiento.ListarExcelMantenimientoDTO;
import org.core.otass.application.dto.mantenimiento.ListarExcelMantenimientoRequestDTO;
import org.core.otass.application.dto.mantenimiento.MantenimientoDetalleDTO;
import org.core.otass.application.dto.mantenimiento.MantenimientoResumenDTO;
import org.core.otass.application.dto.mantenimiento.MantenimientoResumenRequestDTO;
import org.core.otass.application.dto.mantenimiento.OrdenTrabajoGeneradaDTO;
import org.core.otass.application.dto.mantenimiento.ProgramacionDTO;
import org.core.otass.application.dto.mantenimiento.ProgramacionResponseDTO;
import org.core.otass.application.dto.mantenimiento.ProgramacionResumenDTO;
import org.core.otass.application.dto.mantenimiento.RegistroMantenimientoRequestDTO;
import org.core.otass.application.dto.mantenimiento.ResultadoProcesamientoDTO;
import org.core.otass.application.dto.mantenimiento.TipoActividadDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.application.util.LogAuditoriaJson;
import org.core.otass.domain.exception.MantenimientoException;
import org.core.otass.infrastructure.persistence.entity.ActividadEntity;
import org.core.otass.infrastructure.persistence.entity.ColorEntity;
import org.core.otass.infrastructure.persistence.entity.CorrelativoEntity;
import org.core.otass.infrastructure.persistence.entity.EpsEntity;
import org.core.otass.infrastructure.persistence.entity.MaestroTipoEntity;
import org.core.otass.infrastructure.persistence.entity.MantenimientoEntity;
import org.core.otass.infrastructure.persistence.entity.OrdenTrabajoEntity;
import org.core.otass.infrastructure.persistence.entity.ProgramacionEntity;
import org.core.otass.infrastructure.persistence.entity.ServicioEntity;
import org.core.otass.infrastructure.persistence.entity.TipoActividadEntity;
import org.core.otass.infrastructure.persistence.entity.TipoServicioEntity;
import org.core.otass.infrastructure.persistence.repository.JpaActividadRepository;
import org.core.otass.infrastructure.persistence.repository.JpaColorRepository;
import org.core.otass.infrastructure.persistence.repository.JpaCorrelativoRepositorio;
import org.core.otass.infrastructure.persistence.repository.JpaEpsRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroTipoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMantenimientoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaOrdenTrabajoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaProgramacionRepository;
import org.core.otass.infrastructure.persistence.repository.JpaServicioRepository;
import org.core.otass.infrastructure.persistence.repository.JpaTipoActividadRepository;
import org.core.otass.infrastructure.persistence.repository.JpaTipoServicioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class MantenimientoService {
    private final JpaMantenimientoRepository mantenimientoRepository;
    private final JpaTipoActividadRepository tipoActividadRepository;
    private final JpaActividadRepository actividadRepository;
    private final JpaProgramacionRepository programacionRepository;
    private final OrdenTrabajoService ordenTrabajoService;
    private final JpaCorrelativoRepositorio jpaCorrelativoRepositorio;
    private final UbigeoService ubigeoService;
    private final JpaMaestroTipoRepository jpaMaestroTipoRepository;
    private final JpaEpsRepository jpaEpsRepository;
    private final OrdenTrabajoCuadrillaService ordenTrabajoCuadrillaService;
    private final JpaOrdenTrabajoRepository jpaOrdenTrabajoRepository;
    private final LogAuditoriaAccionesService auditoriaService;
    private final JpaColorRepository jpaColorRepository;
    private final JpaTipoServicioRepository jpaTipoServicioRepository;
    private final JpaServicioRepository jpaServicioRepository;

    public Page<List<MantenimientoResumenDTO>> obtenerResumenPorEps(MantenimientoResumenRequestDTO request) {
        Pageable pageable = PageRequest.of(
            request.getPagina() != null ? request.getPagina() - 1 : 0,
            request.getTamanioPagina() != null ? request.getTamanioPagina() : 10
        );
        return mantenimientoRepository.listarResumenPorEps(request.getEpsId(), pageable);
    }

    public List<TipoActividadDTO> listarTiposActividad(Integer epsId) {
        return tipoActividadRepository.findByEps_IdAndEsEliminadoFalse(epsId)
                .stream()
                .map(this::tipoActividadtoDto)
                .toList();
    }

    public List<ActividadDTO> listarActividadesPorTipo(Integer tipoActividadId) {
        return actividadRepository.findByTipoActividad_IdAndEsEliminadoFalse(tipoActividadId)
                .stream()
                .map(this::actividadtoDto)
                .toList();
    }

    public TipoActividadDTO tipoActividadtoDto(TipoActividadEntity entity) {
        return new TipoActividadDTO(
            entity.getId(),
            entity.getCodigo(),
            entity.getNombre(),
            entity.getDescripcion()
        );
    }

    public ActividadDTO actividadtoDto(ActividadEntity entity) {
        return new ActividadDTO(
            entity.getId(),
            entity.getNombre(),
            entity.getCodigo(),
            entity.getDescripcion()
        );
    }

    @Transactional
    public String registrarMantenimiento(RegistroMantenimientoRequestDTO mantenimiento) {
        // Se guarda el mantenimiento
        MantenimientoEntity mantenimientoEntity = new MantenimientoEntity();
        MaestroTipoEntity tipoMantenimiento = jpaMaestroTipoRepository
            .findByEpsIdAndCodigoAndIdentificadorAndEsEliminadoFalse(mantenimiento.getEpsId(), 
                mantenimiento.getMantenimientoCodigo(), mantenimiento.getMantenimientoIdentificador())
                 .orElseThrow(() -> new MantenimientoException("Tipo de Mantenimiento no encontrado"));
        mantenimientoEntity.setTipoMantenimiento(tipoMantenimiento);
        EpsEntity eps = jpaEpsRepository.findById(mantenimiento.getEpsId()).orElse(null);
        if (eps == null) {
            throw new MantenimientoException("EPS no encontrada");
        }
        mantenimientoEntity.setEps(eps);
        mantenimientoEntity.setTipoProgramacion(new MaestroTipoEntity(mantenimiento.getTipoProgramacionId()));
        mantenimientoEntity.setCantidadDias(mantenimiento.getCantidadDias());
        mantenimientoEntity.setCantidadProgramacion(mantenimiento.getCantidadProgramacion());
        mantenimientoEntity.setColor(mantenimiento.getColorId() != null ? new ColorEntity(mantenimiento.getColorId()) : null);
        mantenimientoEntity.setAnio(null != mantenimiento.getAnio() ? mantenimiento.getAnio() : LocalDateTime.now().getYear());
        mantenimientoEntity.setAccesorioId(mantenimiento.getAccesorioId());
        mantenimientoEntity.setAccesorioCodigo(mantenimiento.getAccesorioCodigo());
        mantenimientoEntity.setAccesorioNombre(mantenimiento.getAccesorioNombre());
        mantenimientoEntity.setDireccion(mantenimiento.getDireccion());
        mantenimientoEntity.setReferencia(mantenimiento.getReferencia());
        mantenimientoEntity.setLatitud(mantenimiento.getLatitud());
        mantenimientoEntity.setLongitud(mantenimiento.getLongitud());
        mantenimientoEntity.setCircuito(mantenimiento.getCircuito());
        mantenimientoEntity.setUbigeo(mantenimiento.getUbigeo());

        TipoServicioEntity tipoServicio = jpaTipoServicioRepository.findById(mantenimiento.getTipoServicioId())
                .orElseThrow(() -> new MantenimientoException("Tipo de Servicio de Mantenimiento no encontrado"));

        mantenimientoEntity.setTipoServicio(tipoServicio);
        ServicioEntity servicio = jpaServicioRepository.findById(mantenimiento.getServicioId())
                .orElseThrow(() -> new MantenimientoException("Servicio de Mantenimiento no encontrado"));

        mantenimientoEntity.setServicio(servicio);
        mantenimientoEntity.setUsuarioRegistraId(mantenimiento.getUsuarioRegistraId());
        mantenimientoEntity.setFechaCreacion(LocalDateTime.now());

        CorrelativoEntity correlativo;
        if(mantenimiento.getMantenimientoCodigo().equals("0001")
            && mantenimiento.getMantenimientoIdentificador().equals("17")){
                
            correlativo = jpaCorrelativoRepositorio.findByEps_IdAndTipo_CodigoAndTipo_IdentificadorAndTipo_EsEliminadoFalse(
                mantenimiento.getEpsId(), "0001", "17")
                    .orElseThrow(() -> new MantenimientoException(Constantes.CORRELATIVO_NO_ENCONTRADO));

        } else if(mantenimiento.getMantenimientoCodigo().equals("0002")
            && mantenimiento.getMantenimientoIdentificador().equals("17")){

            correlativo = jpaCorrelativoRepositorio.findByEps_IdAndTipo_CodigoAndTipo_IdentificadorAndTipo_EsEliminadoFalse(
                mantenimiento.getEpsId(), "0002", "17")
                    .orElseThrow(() -> new MantenimientoException(Constantes.CORRELATIVO_NO_ENCONTRADO));
        } else {
            throw new MantenimientoException(Constantes.CORRELATIVO_NO_ENCONTRADO);
        }

        long numeroActual = Long.parseLong(correlativo.getNumeroCorrelativo());
        long nuevoNumero = numeroActual + 1;
        correlativo.setNumeroCorrelativo(String.format("%012d", nuevoNumero)); // mantiene 12 dígitos
        mantenimientoEntity.setNumeroOrden(correlativo.getNumeroCorrelativo());
        MantenimientoEntity mantenimientoPersistido = mantenimientoRepository.save(mantenimientoEntity);
        // Se guarda la programación
        guardarProgramacion(mantenimiento, mantenimientoPersistido);
        // Registrar auditoría de creación de orden de mantenimiento
        String regdOrdn = "Registro de orden de mantenimiento";
        auditoriaService.registrarAuditoriaConTipoMaestro(
                Constantes.MODULO_MANTENIMIENTO,
                Constantes.ACCION_CREACION,
                regdOrdn + " N° " + mantenimientoPersistido.getNumeroOrden(),
                regdOrdn + " N° " + mantenimientoPersistido.getNumeroOrden(),
                "",
                "");
        return mantenimientoPersistido.getNumeroOrden();
    }

    public void guardarProgramacion(RegistroMantenimientoRequestDTO mantenimiento, MantenimientoEntity mantenimientoPersistido) {
        for (ProgramacionDTO programacion : mantenimiento.getProgramaciones()) {
            TipoActividadEntity tipoActividad = tipoActividadRepository.findById(programacion.getTipoActividadId())
                    .orElseThrow(() -> new MantenimientoException("Tipo de actividad no encontrado"));
            ProgramacionEntity programacionEntity = new ProgramacionEntity();

            programacionEntity.setTipoMantenimiento(mantenimientoPersistido.getTipoMantenimiento().getId());
            programacionEntity.setDireccion(mantenimiento.getDireccion());
            programacionEntity.setFechaInicio(programacion.getFechaInicio());
            programacionEntity.setMantenimiento(mantenimientoPersistido);
            programacionEntity.setTipoActividad(tipoActividad);
            programacionEntity.setPlacaId(programacion.getPlacaId());
            programacionEntity.setCuadrillaId(programacion.getCuadrillaId());
            programacionEntity.setUsuarioRegistraId(mantenimiento.getUsuarioRegistraId());
            programacionEntity.setFechaCreacion(LocalDateTime.now());
            ProgramacionEntity programacionPersistido = programacionRepository.save(programacionEntity);
            if (mantenimiento.getEpsId().equals(Constantes.ID_EPS_SEDAPAR)) {
                // Registrar orden de trabajo si es EPS SEDAPAR
                this.registrarOrdenTrabajo(mantenimiento, programacionPersistido);
                // Asignar la orden de trabajo a la cuadrilla
                this.asignarOrdenTrabajo(
                    programacionPersistido.getNumeroOrdenTrabajo(),
                    mantenimiento,
                    programacion.getCuadrillaId(),
                    programacionPersistido.getFechaInicio()
                );
                
            }
        }
    }

    public String registrarOrdenTrabajo(RegistroMantenimientoRequestDTO mantenimiento, ProgramacionEntity programacionPersistido) {
        RegistrarOrdenTrabajoDTO dto = new RegistrarOrdenTrabajoDTO();
        dto.setEpsId(mantenimiento.getEpsId());
        Integer tipoOrdenId = obtenerTipoOrdenTrabajo(mantenimiento.getEpsId());
        dto.setTipoOrdenId(tipoOrdenId);
        Integer prioridadOrdenId = obtenerPrioridadOrdenTrabajo(mantenimiento.getEpsId());
        dto.setPrioridad(prioridadOrdenId);
        dto.setEsIncidente(false);
        dto.setDatosComplementariosDireccion(mantenimiento.getDireccion());
        dto.setReferencia(mantenimiento.getReferencia());
        //obtener ubigeo
        UbigeoDetalleDTO ubigeoDetalle = ubigeoService.obtenerDetalleUbigeo(mantenimiento.getUbigeo());
        dto.setDepartamento(null != ubigeoDetalle ? ubigeoDetalle.getIdDepartamento() : null);
        dto.setProvincia(null != ubigeoDetalle ? ubigeoDetalle.getIdProvincia() : null);
        dto.setDistrito(null != ubigeoDetalle ? ubigeoDetalle.getIdDistrito() : null);
        //obtener circuito
        MaestroTipoEntity circuitoEntity = jpaMaestroTipoRepository
                .findByNombreAndEpsIdAndEsEliminadoFalse(mantenimiento.getCircuito(), mantenimiento.getEpsId())
                .orElse(null);
        dto.setCircuitoId(null != circuitoEntity ? circuitoEntity.getId() : null);
        dto.setTipoServicioId(mantenimiento.getTipoServicioId());
        dto.setServicioId(mantenimiento.getServicioId());
        dto.setLatitud(mantenimiento.getLatitud());
        dto.setLongitud(mantenimiento.getLongitud());
        dto.setUsuarioCreacionId(mantenimiento.getUsuarioRegistraId());
        String numeroOrdenTrabajo = ordenTrabajoService.registrarOrden(dto);
        if (mantenimiento.getEpsId().equals(Constantes.ID_EPS_SEDAPAR)) {
            programacionPersistido.setNumeroOrdenTrabajo(numeroOrdenTrabajo);
            programacionRepository.save(programacionPersistido);
        }
        return numeroOrdenTrabajo;
    }

    public Integer obtenerTipoOrdenTrabajo(Integer epsId) {
        if (Constantes.ID_EPS_SEDAPAR.equals(epsId)) {
            return Constantes.ID_TIPO_ORDEN_MANTENIMIENTO_SEDAPAR;
        } else if (Constantes.ID_EPS_ALN.equals(epsId)) {
            return Constantes.ID_TIPO_ORDEN_MANTENIMIENTO_ALN;
        } else {
            return 0;
        }
    }

    public Integer obtenerPrioridadOrdenTrabajo(Integer epsId) {
        if (Constantes.ID_EPS_SEDAPAR.equals(epsId)) {
            return Constantes.ID_PRIORIDAD_NORMAL_SEDAPAR;
        } else if (Constantes.ID_EPS_ALN.equals(epsId)) {
            return Constantes.ID_PRIORIDAD_NORMAL_ALN;
        } else {
            return 0;
        }
    }

    public void asignarOrdenTrabajo(String numeroOrdenTrabajo, RegistroMantenimientoRequestDTO mantenimiento, 
            Integer cuadrillaId, LocalDateTime fechaInicio) {
        // Asignar la orden de trabajo a la cuadrilla
        OrdenTrabajoEntity ordenTrabajoEntity = jpaOrdenTrabajoRepository
                .findByNumeroOrdenAndEps_IdAndEsEliminadoFalse(numeroOrdenTrabajo, mantenimiento.getEpsId());
        OrdenTrabajoCuadrillaRequestDTO ordenTrabajoCuadrillaRequest = new OrdenTrabajoCuadrillaRequestDTO();
        ordenTrabajoCuadrillaRequest.setEpsId(mantenimiento.getEpsId());
        ordenTrabajoCuadrillaRequest.setOrdenTrabajoId(ordenTrabajoEntity.getId());
        ordenTrabajoCuadrillaRequest.setCuadrillaId(cuadrillaId);
        ordenTrabajoCuadrillaRequest.setUsuarioCreacionId(mantenimiento.getUsuarioRegistraId());
        ordenTrabajoCuadrillaRequest.setFechaProgramacion(fechaInicio);
        ordenTrabajoCuadrillaRequest.setEsEliminado(false);
        ordenTrabajoCuadrillaRequest.setEsEnvioWssp(false);
        ordenTrabajoCuadrillaRequest.setIdPrioridad(ordenTrabajoEntity.getPrioridad() != null ? ordenTrabajoEntity.getPrioridad().getId() : null);
        String formatoStr = ordenTrabajoEntity.getTipoServicio().getFormato();
        ordenTrabajoCuadrillaRequest.setFormatoId(parseIfNumeric(formatoStr));
        ordenTrabajoCuadrillaService.registrarOrdenTrabajoCuadrilla(ordenTrabajoCuadrillaRequest);
    }

    public static Integer parseIfNumeric(String str) {
        return (str != null && str.matches("\\d+")) ? Integer.parseInt(str) : null;
    }

    public List<ListarCalendarioMantenimientoDTO> listarCalendarioMantenimientoPorEps(Integer epsId) {
        return mantenimientoRepository.listarCalendarioMantenimientoPorEps(epsId);
    }

    public Page<MantenimientoResumenDTO> obtenerResumenFiltroPorEps(MantenimientoResumenRequestDTO request) {
        Pageable pageable = PageRequest.of(
            request.getPagina() != null ? request.getPagina() - 1 : 0,
            request.getTamanioPagina() != null ? request.getTamanioPagina() : 10
        );

        LocalDateTime fechaInicioStart = null;
        LocalDateTime fechaInicioEnd = null;

        if (request.getFechaInicio() != null) {
            fechaInicioStart = request.getFechaInicio().atStartOfDay(); // 2025-08-08T00:00
            fechaInicioEnd = request.getFechaInicio().atTime(LocalTime.MAX); // 2025-08-08T23:59:59.999999999
        }

        return mantenimientoRepository.listarResumenPorFiltros(
            request.getEpsId(),
            request.getTipoMantenimientoId(),
            request.getTipoProgramacionId(),
            fechaInicioStart,
            fechaInicioEnd,
            pageable
        );
    }

    public MantenimientoDetalleDTO obtenerDetallePorId(Integer mantenimientoId) {
        MantenimientoEntity m = mantenimientoRepository.findById(mantenimientoId)
                .orElseThrow(() -> new MantenimientoException("Mantenimiento no encontrado"));

        List<ProgramacionResumenDTO> programaciones = m.getProgramaciones().stream()
                .map(p -> new ProgramacionResumenDTO(
                        p.getId(),
                        p.getTipoActividad() != null ? p.getTipoActividad().getId() : null,
                        null,
                        p.getFechaInicio(),
                        p.getNumeroOrdenTrabajo(),
                        p.getPlacaId(),
                        p.getCuadrillaId()
                ))
                .toList();

        return new MantenimientoDetalleDTO(
                m.getId(),
                m.getNumeroOrden(),
                m.getEps().getId(),
                m.getTipoMantenimiento() != null ? m.getTipoMantenimiento().getId() : null,
                m.getTipoMantenimiento().getCodigo(),
                m.getTipoMantenimiento().getIdentificador().trim(),
                m.getAnio(),
                m.getAccesorioId(),
                m.getAccesorioCodigo(),
                m.getAccesorioNombre(),
                m.getDireccion(),
                m.getReferencia(),
                m.getLatitud(),
                m.getLongitud(),
                m.getCircuito(),
                m.getUbigeo(),
                m.getTipoServicio().getId(),
                m.getServicio().getId(),
                m.getTipoProgramacion() != null ? m.getTipoProgramacion().getId() : null,
                m.getCantidadDias(),
                m.getCantidadProgramacion(),
                m.getColor() != null ? m.getColor().getId() : null,
                programaciones
        );
    }

    @Transactional
    public String editarMantenimiento(RegistroMantenimientoRequestDTO dto) {
        MantenimientoEntity mantenimiento = mantenimientoRepository.findById(dto.getMantenimientoId())
            .orElseThrow(() -> new MantenimientoException("Mantenimiento no encontrado"));

        // Registrar auditoría de edición de mantenimiento
        List<String> camposEditar = List.of("direccion", "referencia", "anio");
        String valoresAnteriores = LogAuditoriaJson.extraerCamposComoJson(mantenimiento, camposEditar);
        String valoresNuevos = LogAuditoriaJson.extraerCamposComoJson(dto, camposEditar);

        mantenimiento.setAnio(dto.getAnio());

        MaestroTipoEntity tipoMantenimiento = jpaMaestroTipoRepository
            .findByEpsIdAndCodigoAndIdentificadorAndEsEliminadoFalse(dto.getEpsId(), 
                dto.getMantenimientoCodigo(), dto.getMantenimientoIdentificador())
                .orElseThrow(() -> new MantenimientoException("Tipo de Mantenimiento no encontrado"));

        mantenimiento.setTipoMantenimiento(tipoMantenimiento);

        mantenimiento.setAccesorioId(dto.getAccesorioId());

        mantenimiento.setDireccion(dto.getDireccion());
        mantenimiento.setReferencia(dto.getReferencia());

        mantenimiento.setLatitud(dto.getLatitud());
        mantenimiento.setLongitud(dto.getLongitud());

        mantenimiento.setCircuito(dto.getCircuito());
        mantenimiento.setUbigeo(dto.getUbigeo());
        ColorEntity color = jpaColorRepository.findById(dto.getColorId())
            .orElseThrow(() -> new MantenimientoException("Color de Mantenimiento no encontrado"));
            
        mantenimiento.setColor(color);
        TipoServicioEntity tipoServicio = jpaTipoServicioRepository.findById(dto.getTipoServicioId())
                .orElseThrow(() -> new MantenimientoException("Tipo de Servicio de Mantenimiento no encontrado"));

        ServicioEntity servicio = jpaServicioRepository.findById(dto.getServicioId())
                .orElseThrow(() -> new MantenimientoException("Servicio de Mantenimiento no encontrado"));

        mantenimiento.setTipoServicio(tipoServicio);
        mantenimiento.setCantidadDias(dto.getCantidadDias());
        mantenimiento.setCantidadProgramacion(dto.getCantidadProgramacion());

        mantenimiento.setServicio(servicio);
        MaestroTipoEntity tipoProgramacion = jpaMaestroTipoRepository.findById(dto.getTipoProgramacionId())
            .orElseThrow(() -> new MantenimientoException("Tipo de Programacion de Mantenimiento no encontrado"));

        mantenimiento.setTipoProgramacion(tipoProgramacion);

        // Paso 1: Obtener las programaciones actuales
        List<ProgramacionEntity> programacionesActuales = programacionRepository.findByMantenimiento_Id(mantenimiento.getId());

        // Paso 2: Obtener IDs que vienen en el request (las que deben mantenerse)
        Set<Integer> idsProgramacionesEnviadas = dto.getProgramaciones().stream()
            .map(ProgramacionDTO::getProgramacionId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        // Paso 3: Eliminar programaciones que ya no están en la lista
        for (ProgramacionEntity actual : programacionesActuales) {
            if (!idsProgramacionesEnviadas.contains(actual.getId())) {
                programacionRepository.delete(actual); // Eliminar físicamente
            }
        }

        // Paso 4: Crear o actualizar programaciones
        for (ProgramacionDTO programacionDTO : dto.getProgramaciones()) {
            if (programacionDTO.getProgramacionId() != null) {
                // EDICIÓN
                ProgramacionEntity programacionExistente = programacionRepository.findById(programacionDTO.getProgramacionId())
                    .orElseThrow(() -> new MantenimientoException("Programación no encontrada con id: " + programacionDTO.getProgramacionId()));

                programacionExistente.setFechaInicio(programacionDTO.getFechaInicio());
                programacionExistente.setTipoActividad(new TipoActividadEntity(programacionDTO.getTipoActividadId()));
                programacionExistente.setPlacaId(programacionDTO.getPlacaId());
                programacionExistente.setCuadrillaId(programacionDTO.getCuadrillaId());
                programacionExistente.setFechaModificacion(LocalDateTime.now());
                programacionExistente.setUsuarioModificaId(dto.getUsuarioRegistraId());
                programacionRepository.save(programacionExistente);

            } else {
                // CREACIÓN
                ProgramacionEntity nueva = new ProgramacionEntity();
                nueva.setFechaInicio(programacionDTO.getFechaInicio());
                nueva.setTipoActividad(new TipoActividadEntity(programacionDTO.getTipoActividadId()));
                nueva.setPlacaId(programacionDTO.getPlacaId());
                nueva.setCuadrillaId(programacionDTO.getCuadrillaId());
                nueva.setFechaCreacion(LocalDateTime.now());
                nueva.setUsuarioRegistraId(dto.getUsuarioRegistraId());
                nueva.setMantenimiento(mantenimiento);

                programacionRepository.save(nueva);

                if (dto.getEpsId().equals(Constantes.ID_EPS_SEDAPAR)) {
                    // Registrar orden de trabajo si es EPS SEDAPAR
                    this.registrarOrdenTrabajo(dto, nueva);
                    // Asignar la orden de trabajo a la cuadrilla
                    this.asignarOrdenTrabajo(nueva.getNumeroOrdenTrabajo(), dto, programacionDTO.getCuadrillaId(), nueva.getFechaInicio());
                }
            }
        }

        // Actualizar datos del mantenimiento
        mantenimiento.setUsuarioModificaId(dto.getUsuarioRegistraId());
        mantenimiento.setFechaModificacion(LocalDateTime.now());
        mantenimientoRepository.save(mantenimiento);

        // Registrar auditoría de edición de mantenimiento
        String editOrdn = "Edición de orden de mantenimiento N° ";
        auditoriaService.registrarAuditoriaConTipoMaestro(
                Constantes.MODULO_MANTENIMIENTO,
                Constantes.ACCION_ACTUALIZACION,
                editOrdn + mantenimiento.getNumeroOrden(),
                "", valoresNuevos,
                valoresAnteriores);

        return mantenimiento.getNumeroOrden();
    }

    public List<ListarExcelMantenimientoDTO> listarExcelMantenimientoPorEps(ListarExcelMantenimientoRequestDTO request) {
        
        LocalDateTime fechaInicioStart = null;
        LocalDateTime fechaInicioEnd = LocalDateTime.now();

        if (request.getFechaInicio() != null) {
            fechaInicioStart = request.getFechaInicio().atStartOfDay(); // 2025-08-08T00:00
        }
        return mantenimientoRepository.listarExcelMantenimientoPorEps(request.getEpsId(), request.getTipoMantenimientoId(),
            request.getTipoProgramacionId(), fechaInicioStart, fechaInicioEnd);
    }

    @Transactional
    public ResultadoProcesamientoDTO procesarMantenimientos(Integer epsId, LocalDate fechaFiltro, Integer usuarioId) {
        LocalDateTime horaInicio = LocalDateTime.now();

        LocalDateTime inicioDia = fechaFiltro.atStartOfDay();
        LocalDateTime finDia = fechaFiltro.plusDays(1).atStartOfDay();

        List<MantenimientoEntity> mantenimientos = mantenimientoRepository
            .listarMantenimientosConProgramacionesPorFecha(epsId, inicioDia, finDia);

        List<OrdenTrabajoGeneradaDTO> resultado = new ArrayList<>();

        for (MantenimientoEntity mantenimiento : mantenimientos) {
            RegistroMantenimientoRequestDTO registroMantenimiento = new RegistroMantenimientoRequestDTO();
            registroMantenimiento.setEpsId(mantenimiento.getEps().getId());
            registroMantenimiento.setDireccion(mantenimiento.getDireccion());
            registroMantenimiento.setReferencia(mantenimiento.getReferencia());
            registroMantenimiento.setUbigeo(mantenimiento.getUbigeo());
            registroMantenimiento.setCircuito(mantenimiento.getCircuito());
            registroMantenimiento.setTipoServicioId(mantenimiento.getTipoServicio().getId());
            registroMantenimiento.setServicioId(mantenimiento.getServicio().getId());
            registroMantenimiento.setLatitud(mantenimiento.getLatitud());
            registroMantenimiento.setLongitud(mantenimiento.getLongitud());
            registroMantenimiento.setUsuarioRegistraId(usuarioId);

            String numeroOrdenTrabajo = this.registrarOrdenTrabajo(registroMantenimiento, null);

            for (ProgramacionEntity programacion : mantenimiento.getProgramaciones()) {
                if (programacion.getFechaInicio() != null &&
                    !programacion.getFechaInicio().isBefore(inicioDia) &&
                    programacion.getFechaInicio().isBefore(finDia)) {

                    programacion.setNumeroOrdenTrabajo(numeroOrdenTrabajo);
                    programacion.setFechaModificacion(LocalDateTime.now());
                    programacion.setUsuarioModificaId(usuarioId);
                    programacionRepository.save(programacion);
                }
            }
            // Registrar auditoría de creación de orden de mantenimiento
            List<String> camposEditar = List.of("numeroOrdenTrabajo");
            OrdenTrabajoGeneradaDTO dtoNuevo = new OrdenTrabajoGeneradaDTO(null, numeroOrdenTrabajo);
            String valoresNuevos = LogAuditoriaJson.extraerCamposComoJson(dtoNuevo, camposEditar);
            OrdenTrabajoGeneradaDTO dto = new OrdenTrabajoGeneradaDTO(null, null);
            String valorAnterior = LogAuditoriaJson.extraerCamposComoJson(dto, camposEditar);
            String regdOrdn = "Actualización de orden de mantenimiento N° ";
            auditoriaService.registrarAuditoriaConTipoMaestro(
                    Constantes.MODULO_MANTENIMIENTO,
                    Constantes.ACCION_ACTUALIZACION,
                    regdOrdn + mantenimiento.getNumeroOrden(),
                    "",
                    valoresNuevos,
                    valorAnterior);

            resultado.add(new OrdenTrabajoGeneradaDTO(mantenimiento.getNumeroOrden(), numeroOrdenTrabajo));
        }

        LocalDateTime horaFin = LocalDateTime.now();

        return new ResultadoProcesamientoDTO(
            horaInicio,
            horaFin,
            resultado.size(),
            resultado
        );
    }

    public List<ProgramacionResponseDTO> obtenerProgramacionesPorFiltros(FiltroProgramacionRequestDTO filtro) {
        return programacionRepository.buscarProgramacionesPorFiltros(
            filtro.getEpsId(),
            filtro.getAnio(),
            filtro.getAccesorioId(),
            filtro.getAccesorioCodigo()
        );
    }

}
