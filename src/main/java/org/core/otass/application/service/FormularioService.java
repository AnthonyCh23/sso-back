package org.core.otass.application.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.core.otass.application.dto.AlternativaDTO;
import org.core.otass.application.dto.FormularioCopiaRequestDTO;
import org.core.otass.application.dto.FormularioDTO;
import org.core.otass.application.dto.FormularioListaResponseDTO;
import org.core.otass.application.dto.FormularioResponseDTO;
import org.core.otass.application.dto.PreguntaDTO;
import org.core.otass.application.dto.SeccionDTO;
import org.core.otass.application.dto.TipoCampoListaDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.domain.exception.FormularioExcepcion;
import org.core.otass.domain.exception.FormularioPendienteException;
import org.core.otass.infrastructure.config.security.JwtAuthenticatedUser;
import org.core.otass.infrastructure.persistence.entity.AlternativaEntity;
import org.core.otass.infrastructure.persistence.entity.FormularioEntity;
import org.core.otass.infrastructure.persistence.entity.FormularioOrdenTrabajoEntity;
import org.core.otass.infrastructure.persistence.entity.MaestroPreguntaEntity;
import org.core.otass.infrastructure.persistence.entity.PreguntaEntity;
import org.core.otass.infrastructure.persistence.entity.SeccionEntity;
import org.core.otass.infrastructure.persistence.entity.TipoServicioEntity;
import org.core.otass.infrastructure.persistence.repository.JpaEpsRepository;
import org.core.otass.infrastructure.persistence.repository.JpaFormularioOrdenTrabajoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaFormularioRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroPreguntaRepository;
import org.core.otass.infrastructure.persistence.repository.JpaTipoServicioRepository;
import org.core.otass.infrastructure.persistence.repository.JpaUsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FormularioService {

    private final JpaFormularioRepository formularioRepository;
    private final JpaEpsRepository epsRepository;
    private final JpaMaestroPreguntaRepository maestroPreguntaRepository;
    private final JpaUsuarioRepository usuarioRepository;
    private final LogAuditoriaAccionesService logAuditoriaAccionesService;
    private final JpaTipoServicioRepository tipoServicioRepository;
    private final JpaFormularioOrdenTrabajoRepository formularioOrdenTrabajoRepository;

    public List<FormularioResponseDTO> obtenerFormulariosPorEpsId(Integer epsId) {
        return formularioRepository.findByEpsId(epsId);
    }

    public List<TipoCampoListaDTO> listaTipoCampoPreguntaEps(Integer epsId) {
        return maestroPreguntaRepository.listaTipoCampoPreguntaEps(epsId);
    }

    public Page<FormularioListaResponseDTO> findAllFormularioEpsPaginado(Integer epsId, LocalDate fechaInicio,
            LocalDate fechaFin,
            Integer usuarioId, Integer pagina, Integer tamanioPagina) {
        LocalDateTime fechaDesde = null;
        LocalDateTime fechaHasta = null;
        if (fechaInicio != null) {
            fechaDesde = fechaInicio.atStartOfDay();
        }
        if (fechaFin != null) {
            fechaHasta = fechaFin.atTime(23, 59, 59);
        }
        Pageable pageable = PageRequest.of(pagina - 1, tamanioPagina);

        return formularioRepository.findAllFormularioEpsPaginado(epsId, fechaDesde, fechaHasta, usuarioId, pageable);
    }

    private String generarNuevoCodigo() {
        Integer ultimo = formularioRepository.obtenerUltimoNumeroCodigo();
        int nuevoNumero = (ultimo != null) ? ultimo + 1 : 1;
        return String.format("C%03d", nuevoNumero);
    }

    @Transactional
    public Integer crearFormulario(FormularioDTO dto) {
        Integer usuarioId = JwtAuthenticatedUser.getIdUsuario();

        FormularioEntity formulario = buildFormulario(dto, usuarioId);
        Map<Integer, SeccionEntity> tempIdToSeccion = new HashMap<>();

        List<SeccionEntity> secciones = mapSecciones(formulario, dto.getSecciones(), tempIdToSeccion);

        asignarJerarquiaSecciones(secciones, dto.getSecciones(), tempIdToSeccion);

        formulario.setSecciones(secciones);
        formularioRepository.save(formulario);

        auditoriaFormulario(formulario);

        return formulario.getId();
    }

    private FormularioEntity buildFormulario(FormularioDTO dto, Integer usuarioId) {
        FormularioEntity formulario = new FormularioEntity();
        formulario.setEps(epsRepository.findById(dto.getEpsId()).orElseThrow());
        formulario.setTitulo(dto.getTitulo());
        formulario.setDescripcion(dto.getDescripcion());
        formulario.setVersion(dto.getVersion());
        formulario.setEsEliminado(false);
        formulario.setFechaCreacion(LocalDateTime.now());
        formulario.setTipoVista(dto.getTipoVista());
        formulario.setUsuarioRegistraId(usuarioRepository.findById(usuarioId).orElseThrow());
        formulario.setCodigo(generarNuevoCodigo());
        return formulario;
    }

    private List<SeccionEntity> mapSecciones(FormularioEntity formulario,
                                            List<SeccionDTO> seccionesDTO,
                                            Map<Integer, SeccionEntity> tempIdToSeccion) {

        return Optional.ofNullable(seccionesDTO).orElse(Collections.emptyList())
                .stream()
                .map(s -> buildSeccion(formulario, s, tempIdToSeccion))
                .toList();
    }

    private SeccionEntity buildSeccion(FormularioEntity formulario,
                                    SeccionDTO s,
                                    Map<Integer, SeccionEntity> tempIdToSeccion) {
        SeccionEntity seccion = new SeccionEntity();
        seccion.setFormulario(formulario);
        seccion.setNombre(s.getNombre());
        seccion.setOrden(s.getOrden());
        seccion.setFechaCreacion(LocalDateTime.now());
        seccion.setNivel(s.getNivel());

        if (s.getTempId() != null) {
            tempIdToSeccion.put(s.getTempId(), seccion);
        }

        List<PreguntaEntity> preguntas = mapPreguntas(seccion, formulario, s.getPreguntas());
        seccion.setPreguntas(preguntas);

        return seccion;
    }

    private List<PreguntaEntity> mapPreguntas(SeccionEntity seccion,
                                            FormularioEntity formulario,
                                            List<PreguntaDTO> preguntaDTOs) {

        List<PreguntaDTO> preguntasDTO = Optional.ofNullable(preguntaDTOs).orElse(Collections.emptyList());
        Map<Integer, PreguntaEntity> preguntaTempMap = new HashMap<>();
        List<PreguntaEntity> preguntas = new ArrayList<>();

        for (PreguntaDTO p : preguntasDTO) {
            PreguntaEntity pregunta = new PreguntaEntity();
            pregunta.setSeccion(seccion);
            pregunta.setFormulario(formulario);
            pregunta.setNombre(p.getNombre());
            pregunta.setObligatorio(p.getObligatorio());
            pregunta.setTipoPregunta(maestroPreguntaRepository.findById(p.getTipoPreguntaId()).orElse(null));
            pregunta.setTipoCampo(maestroPreguntaRepository.findById(p.getTipoCampoId()).orElse(null));
            pregunta.setOrden(p.getOrden());
            pregunta.setEsEliminado(false);
            pregunta.setFechaCreacion(LocalDateTime.now());
            pregunta.setCategoria(p.getCategoria());
            pregunta.setAlternativas(mapAlternativas(pregunta, p.getAlternativas()));

            preguntas.add(pregunta);
            if (p.getId() != null) {
                preguntaTempMap.put(p.getId(), pregunta);
            }
        }

        for (int i = 0; i < preguntasDTO.size(); i++) {
            PreguntaDTO p = preguntasDTO.get(i);
            if (p.getPreguntaParentId() != null) {
                PreguntaEntity padre = preguntaTempMap.get(p.getPreguntaParentId());
                if (padre != null) {
                    preguntas.get(i).setPreguntaParent(padre);
                }
            }
        }

        return preguntas;
    }

    private List<AlternativaEntity> mapAlternativas(PreguntaEntity pregunta, List<AlternativaDTO> alternativasDTO) {
        return Optional.ofNullable(alternativasDTO).orElse(Collections.emptyList())
                .stream()
                .map(a -> buildAlternativa(pregunta, a))
                .toList();
    }

    private AlternativaEntity buildAlternativa(PreguntaEntity pregunta, AlternativaDTO a) {
        AlternativaEntity alternativa = new AlternativaEntity();
        alternativa.setPregunta(pregunta);
        alternativa.setEtiqueta(a.getEtiqueta());
        alternativa.setNombre(a.getNombre());
        alternativa.setOrden(a.getOrden());
        alternativa.setHabilitaInput(a.getHabilitaInput());
        alternativa.setAyuda(a.getAyuda());
        alternativa.setFechaCreacion(LocalDateTime.now());
        return alternativa;
    }

    private void asignarJerarquiaSecciones(List<SeccionEntity> secciones,
                                        List<SeccionDTO> seccionesDTO,
                                        Map<Integer, SeccionEntity> tempIdToSeccion) {
        for (int i = 0; i < seccionesDTO.size(); i++) {
            SeccionDTO s = seccionesDTO.get(i);
            if (s.getSeccionNivelTempId() != null) {
                SeccionEntity padre = tempIdToSeccion.get(s.getSeccionNivelTempId());
                if (padre != null) {
                    secciones.get(i).setSeccionNivel(padre);
                }
            }
        }
    }

    private void auditoriaFormulario(FormularioEntity formulario) {
        logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(
                Constantes.MODULO_FORMULARIOS,
                Constantes.ACCION_CREACION,
                "Registro de nuevo formulario: " + formulario.getTitulo(),
                "",
                "",
                ""
        );
    }


    @Transactional
    public Integer copiarFormulario(FormularioCopiaRequestDTO requestDTO) {
        Integer usuarioId = JwtAuthenticatedUser.getIdUsuario();
        FormularioEntity original = obtenerFormularioOriginal(requestDTO.getFormularioId());
        FormularioEntity nuevo = crearNuevoFormulario(original, requestDTO, usuarioId);
        List<SeccionEntity> nuevasSecciones = copiarSecciones(original, nuevo);
        asignarRelacionesSecciones(nuevasSecciones, original.getSecciones());
        nuevo.setSecciones(nuevasSecciones);
        formularioRepository.save(nuevo);
        registrarAuditoria(original, nuevo);
        return nuevo.getId();
    }

    private FormularioEntity obtenerFormularioOriginal(Integer formularioId) {
        return formularioRepository.findById(formularioId)
                .orElseThrow(() -> new EntityNotFoundException("Formulario original no encontrado"));
    }

    private FormularioEntity crearNuevoFormulario(FormularioEntity original, FormularioCopiaRequestDTO requestDTO, Integer usuarioId) {
        FormularioEntity nuevo = new FormularioEntity();
        nuevo.setEps(original.getEps());
        nuevo.setTitulo(requestDTO.getTitulo());
        nuevo.setDescripcion(requestDTO.getDescripcion());
        nuevo.setVersion("1.0");
        nuevo.setTipoVista(original.getTipoVista());
        nuevo.setEsEliminado(false);
        nuevo.setFechaCreacion(LocalDateTime.now());
        nuevo.setUsuarioRegistraId(usuarioRepository.findById(usuarioId).orElseThrow());
        nuevo.setCodigo(generarNuevoCodigo());
        return nuevo;
    }

    private List<SeccionEntity> copiarSecciones(FormularioEntity original, FormularioEntity nuevo) {
        List<SeccionEntity> nuevasSecciones = new ArrayList<>();
        Map<Integer, SeccionEntity> idToNuevaSeccion = new HashMap<>();

        for (SeccionEntity seccionOriginal : original.getSecciones()) {
            if (Boolean.TRUE.equals(seccionOriginal.getEsEliminado())) continue;
            SeccionEntity nuevaSeccion = copiarSeccion(seccionOriginal, nuevo);
            nuevasSecciones.add(nuevaSeccion);
            idToNuevaSeccion.put(seccionOriginal.getId(), nuevaSeccion);
        }

        return nuevasSecciones;
    }

    private SeccionEntity copiarSeccion(SeccionEntity original, FormularioEntity nuevo) {
        SeccionEntity nuevaSeccion = new SeccionEntity();
        nuevaSeccion.setFormulario(nuevo);
        nuevaSeccion.setNombre(original.getNombre());
        nuevaSeccion.setOrden(original.getOrden());
        nuevaSeccion.setNivel(original.getNivel());
        nuevaSeccion.setFechaCreacion(LocalDateTime.now());
        nuevaSeccion.setEsEliminado(false);
        nuevaSeccion.setPreguntas(copiarPreguntas(original.getPreguntas(), nuevaSeccion, nuevo));
        return nuevaSeccion;
    }

    private List<PreguntaEntity> copiarPreguntas(List<PreguntaEntity> originales, SeccionEntity nuevaSeccion, FormularioEntity nuevo) {
        List<PreguntaEntity> nuevasPreguntas = new ArrayList<>();
        Map<Integer, PreguntaEntity> idToNuevaPregunta = new HashMap<>();

        for (PreguntaEntity preguntaOriginal : originales) {
            if (Boolean.TRUE.equals(preguntaOriginal.getEsEliminado())) continue;
            PreguntaEntity nuevaPregunta = copiarPregunta(preguntaOriginal, nuevaSeccion, nuevo);
            nuevasPreguntas.add(nuevaPregunta);
            idToNuevaPregunta.put(preguntaOriginal.getId(), nuevaPregunta);
        }

        asignarRelacionesPreguntas(nuevasPreguntas, idToNuevaPregunta);
        return nuevasPreguntas;
    }

    private PreguntaEntity copiarPregunta(PreguntaEntity original, SeccionEntity nuevaSeccion, FormularioEntity nuevo) {
        PreguntaEntity nuevaPregunta = new PreguntaEntity();
        nuevaPregunta.setSeccion(nuevaSeccion);
        nuevaPregunta.setFormulario(nuevo);
        nuevaPregunta.setNombre(original.getNombre());
        nuevaPregunta.setObligatorio(original.getObligatorio());
        nuevaPregunta.setTipoPregunta(original.getTipoPregunta());
        nuevaPregunta.setTipoCampo(original.getTipoCampo());
        nuevaPregunta.setHabilitaSubPregunta(original.getHabilitaSubPregunta());
        nuevaPregunta.setOrden(original.getOrden());
        nuevaPregunta.setEsEliminado(false);
        nuevaPregunta.setFechaCreacion(LocalDateTime.now());
        nuevaPregunta.setAlternativas(copiarAlternativas(original.getAlternativas(), nuevaPregunta));
        return nuevaPregunta;
    }

    private List<AlternativaEntity> copiarAlternativas(List<AlternativaEntity> originales, PreguntaEntity nuevaPregunta) {
        List<AlternativaEntity> nuevasAlternativas = new ArrayList<>();
        for (AlternativaEntity alternativaOriginal : originales) {
            if (Boolean.TRUE.equals(alternativaOriginal.getEsEliminado())) continue;
            AlternativaEntity nuevaAlternativa = copiarAlternativa(alternativaOriginal, nuevaPregunta);
            nuevasAlternativas.add(nuevaAlternativa);
        }
        return nuevasAlternativas;
    }

    private AlternativaEntity copiarAlternativa(AlternativaEntity original, PreguntaEntity nuevaPregunta) {
        AlternativaEntity nuevaAlternativa = new AlternativaEntity();
        nuevaAlternativa.setPregunta(nuevaPregunta);
        nuevaAlternativa.setEtiqueta(original.getEtiqueta());
        nuevaAlternativa.setNombre(original.getNombre());
        nuevaAlternativa.setOrden(original.getOrden());
        nuevaAlternativa.setHabilitaInput(original.getHabilitaInput());
        nuevaAlternativa.setHabilitaOtraAlternativa(original.getHabilitaOtraAlternativa());
        nuevaAlternativa.setObligatorio(original.getObligatorio());
        nuevaAlternativa.setTipoCampo(original.getTipoCampo());
        nuevaAlternativa.setEsOtro(original.getEsOtro());
        nuevaAlternativa.setLongitudMin(original.getLongitudMin());
        nuevaAlternativa.setLongitudMax(original.getLongitudMax());
        nuevaAlternativa.setActivaOtro(original.getActivaOtro());
        nuevaAlternativa.setAyuda(original.getAyuda());
        nuevaAlternativa.setFechaCreacion(LocalDateTime.now());
        nuevaAlternativa.setEsEliminado(false);
        return nuevaAlternativa;
    }

    private void asignarRelacionesPreguntas(List<PreguntaEntity> nuevasPreguntas, Map<Integer, PreguntaEntity> idToNuevaPregunta) {
        for (PreguntaEntity preguntaOriginal : nuevasPreguntas) {
            if (preguntaOriginal.getPreguntaParent() != null) {
                PreguntaEntity nuevaParent = idToNuevaPregunta.get(preguntaOriginal.getPreguntaParent().getId());
                if (nuevaParent != null) {
                    preguntaOriginal.setPreguntaParent(nuevaParent);
                }
            }
        }
    }

    private void asignarRelacionesSecciones(List<SeccionEntity> nuevasSecciones, List<SeccionEntity> originales) {
        Map<Integer, SeccionEntity> idToNuevaSeccion = nuevasSecciones.stream()
                .collect(Collectors.toMap(SeccionEntity::getId, seccion -> seccion));
        for (SeccionEntity seccionOriginal : originales) {
            if (seccionOriginal.getSeccionNivel() != null) {
                SeccionEntity nueva = idToNuevaSeccion.get(seccionOriginal.getId());
                SeccionEntity nuevaPadre = idToNuevaSeccion.get(seccionOriginal.getSeccionNivel().getId());
                if (nueva != null && nuevaPadre != null) {
                    nueva.setSeccionNivel(nuevaPadre);
                }
            }
        }
    }

    private void registrarAuditoria(FormularioEntity original, FormularioEntity nuevo) {
        logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(
                Constantes.MODULO_FORMULARIOS,
                Constantes.ACCION_CREACION,
                "Copia de formulario: " + original.getTitulo() + " -> " + nuevo.getTitulo(),
                "",
                "",
                "");
    }

    public FormularioDTO obtenerFormularioPorId(Integer formularioId) {
        FormularioEntity formulario = formularioRepository.findById(formularioId)
                .orElseThrow(() -> new EntityNotFoundException(Constantes.FORMULARIO_NO_ENCONTRADO + formularioId));

        FormularioDTO dto = mapearFormulario(formulario);
        dto.setSecciones(mapearSeccionesNoEliminadas(formulario.getSecciones()));
        return dto;
    }

    private FormularioDTO mapearFormulario(FormularioEntity entity) {
        FormularioDTO dto = new FormularioDTO();
        dto.setId(entity.getId());
        dto.setEpsId(entity.getEps().getId());
        dto.setTitulo(entity.getTitulo());
        dto.setDescripcion(entity.getDescripcion());
        dto.setVersion(entity.getVersion());
        dto.setTipoVista(entity.getTipoVista());
        return dto;
    }

    private List<SeccionDTO> mapearSeccionesNoEliminadas(List<SeccionEntity> secciones) {
        return Optional.ofNullable(secciones)
                .orElse(Collections.emptyList())
                .stream()
                .filter(seccion -> !Boolean.TRUE.equals(seccion.getEsEliminado()))
                .map(this::mapearSeccion)
                .collect(Collectors.toList());
    }

    private SeccionDTO mapearSeccion(SeccionEntity entity) {
        SeccionDTO dto = new SeccionDTO();
        dto.setId(entity.getId());
        dto.setNombre(entity.getNombre());
        dto.setOrden(entity.getOrden());
        dto.setNivel(entity.getNivel());
        dto.setSeccionNivelId(Optional.ofNullable(entity.getSeccionNivel()).map(SeccionEntity::getId).orElse(null));

        List<PreguntaDTO> preguntas = mapearPreguntasNoEliminadas(entity.getPreguntas());
        dto.setPreguntas(preguntas);
        return dto;
    }

    private List<PreguntaDTO> mapearPreguntasNoEliminadas(List<PreguntaEntity> preguntas) {
        return Optional.ofNullable(preguntas)
                .orElse(Collections.emptyList())
                .stream()
                .filter(pregunta -> !Boolean.TRUE.equals(pregunta.getEsEliminado()))
                .map(this::mapearPregunta)
                .collect(Collectors.toList());
    }

    private PreguntaDTO mapearPregunta(PreguntaEntity entity) {
        PreguntaDTO dto = new PreguntaDTO();
        dto.setId(entity.getId());
        dto.setNombre(entity.getNombre());
        dto.setObligatorio(entity.getObligatorio());
        dto.setTipoPreguntaId(Optional.ofNullable(entity.getTipoPregunta()).map(MaestroPreguntaEntity::getId).orElse(null));
        dto.setTipoCampoId(Optional.ofNullable(entity.getTipoCampo()).map(MaestroPreguntaEntity::getId).orElse(null));
        dto.setOrden(entity.getOrden());
        dto.setCategoria(entity.getCategoria());
        dto.setPreguntaParentId(Optional.ofNullable(entity.getPreguntaParent()).map(PreguntaEntity::getId).orElse(null));

        List<AlternativaDTO> alternativas = mapearAlternativasNoEliminadas(entity.getAlternativas());
        dto.setAlternativas(alternativas);
        return dto;
    }

    private List<AlternativaDTO> mapearAlternativasNoEliminadas(List<AlternativaEntity> alternativas) {
        return Optional.ofNullable(alternativas)
                .orElse(Collections.emptyList())
                .stream()
                .filter(alternativa -> !Boolean.TRUE.equals(alternativa.getEsEliminado()))
                .map(this::mapearAlternativa)
                .collect(Collectors.toList());
    }

    private AlternativaDTO mapearAlternativa(AlternativaEntity entity) {
        AlternativaDTO dto = new AlternativaDTO();
        dto.setId(entity.getId());
        dto.setEtiqueta(entity.getEtiqueta());
        dto.setNombre(entity.getNombre());
        dto.setOrden(entity.getOrden());
        dto.setHabilitaInput(entity.getHabilitaInput());
        dto.setAyuda(entity.getAyuda());
        return dto;
    }

    public FormularioDTO obtenerFormularioPorTipoServicio(Integer tipoServicioId) {
        // 1. Buscar el tipo de servicio
        TipoServicioEntity tipoServicio = tipoServicioRepository.findById(tipoServicioId)
                .orElseThrow(() -> new EntityNotFoundException("Tipo de servicio no encontrado con id: " + tipoServicioId));

        // 2. Obtener el formulario asociado
        FormularioEntity formulario = tipoServicio.getFormulario();
        if (formulario == null) {
            throw new EntityNotFoundException("El tipo de servicio no tiene formulario asociado");
        }

        // 3. Retornar el DTO del formulario
        return obtenerFormularioPorId(formulario.getId());
    }

    public FormularioDTO obtenerFormularioPorOrdenTrabajo(Integer ordenTrabajoId) {
        FormularioOrdenTrabajoEntity formularioOrdenTrabajo = formularioOrdenTrabajoRepository
                .findByOrdenTrabajo_Id(ordenTrabajoId)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró el formulario asociado a la orden de trabajo"));

        FormularioEntity formulario = formularioOrdenTrabajo.getFormulario();
        if (formulario == null) {
            throw new EntityNotFoundException("El formulario asociado a la orden de trabajo no existe");
        }
        return obtenerFormularioPorId(formulario.getId());
    }

    @Transactional
    public String eliminarFormularioLogico(Integer formularioId) {
        FormularioEntity formulario = formularioRepository.findById(formularioId)
                .orElseThrow(() -> new EntityNotFoundException(Constantes.FORMULARIO_NO_ENCONTRADO + formularioId));

        List<FormularioOrdenTrabajoEntity> pendientes = formularioOrdenTrabajoRepository
                .findByFormularioIdAndEstado(formularioId, 0);

        if (!pendientes.isEmpty()) {
            List<String> numerosOrden = pendientes.stream()
                    .map(fot -> fot.getOrdenTrabajo().getNumeroOrden())
                    .toList();

            String mensaje = "No se puede eliminar el formulario. Está asociado a órdenes de trabajo pendientes.";
            throw new FormularioPendienteException(mensaje, numerosOrden);
        }

        formulario.setEsEliminado(true);
        formularioRepository.save(formulario);

        logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(
                Constantes.MODULO_FORMULARIOS,
                Constantes.ACCION_ELIMINACION,
                "Eliminación de formulario: " + formulario.getTitulo(),
                "", "", "");

        return "Formulario eliminado con éxito.";
    }

    @Transactional
    public Integer modificarFormulario(Integer formularioId, FormularioDTO dto) {
        Integer usuarioId = JwtAuthenticatedUser.getIdUsuario();
        FormularioEntity formulario = formularioRepository.findById(formularioId)
                .orElseThrow(() -> new EntityNotFoundException(Constantes.FORMULARIO_NO_ENCONTRADO + formularioId));

        // Captura estado anterior para auditoría
        FormularioDTO estadoAnteriorDTO = obtenerFormularioPorId(formularioId);

        // Actualiza datos principales y versión
        actualizarDatosPrincipales(formulario, dto, usuarioId);

        // Borrado lógico de elementos existentes
        borrarLogicoElementosExistentes(formulario);

        // Crea y asigna nuevos elementos
        List<SeccionEntity> nuevasSecciones = crearNuevasSecciones(dto.getSecciones(), formulario);
        formulario.setSecciones(nuevasSecciones);

        // Asigna jerarquía de secciones (padre-hijo)
        asignarJerarquiaSecciones(nuevasSecciones, dto.getSecciones());

        formularioRepository.save(formulario);

        // Captura estado nuevo y registra auditoría
        FormularioDTO estadoNuevoDTO = obtenerFormularioPorId(formularioId);
        registrarAuditoriaModificacion(estadoAnteriorDTO, estadoNuevoDTO, formulario.getTitulo());

        return formulario.getId();
    }

    private void actualizarDatosPrincipales(FormularioEntity formulario, FormularioDTO dto, Integer usuarioId) {
        formulario.setTitulo(dto.getTitulo());
        formulario.setDescripcion(dto.getDescripcion());
        formulario.setTipoVista(dto.getTipoVista());
        formulario.setFechaModificacion(LocalDateTime.now());
        formulario.setUsuarioModifica(usuarioRepository.findById(usuarioId).orElseThrow());

        // Manejo de versión simplificado
        String versionActual = formulario.getVersion();
        if (versionActual != null && !versionActual.isEmpty()) {
            String[] partes = versionActual.split("\\.");
            try {
                int major = Integer.parseInt(partes[0]);
                formulario.setVersion((major + 1) + ".0");
            } catch (NumberFormatException e) {
                formulario.setVersion("1.0");
            }
        } else {
            formulario.setVersion("1.0");
        }
    }

    private void borrarLogicoElementosExistentes(FormularioEntity formulario) {
        Optional.ofNullable(formulario.getSecciones())
                .orElse(Collections.emptyList())
                .forEach(seccion -> {
                    seccion.setEsEliminado(true);
                    Optional.ofNullable(seccion.getPreguntas())
                            .orElse(Collections.emptyList())
                            .forEach(pregunta -> {
                                pregunta.setEsEliminado(true);
                                Optional.ofNullable(pregunta.getAlternativas())
                                        .orElse(Collections.emptyList())
                                        .forEach(AlternativaEntity::setEsEliminadoTrue);
                            });
                });
    }

    private List<SeccionEntity> crearNuevasSecciones(List<SeccionDTO> seccionDTOs, FormularioEntity formulario) {
        if (seccionDTOs == null || seccionDTOs.isEmpty()) {
            return Collections.emptyList();
        }

        List<SeccionEntity> secciones = seccionDTOs.stream()
                .map(s -> crearSeccion(s, formulario))
                .collect(Collectors.toList());

        // Segunda pasada: asignar preguntas y alternativas a cada sección
        for (int i = 0; i < seccionDTOs.size(); i++) {
            SeccionEntity seccion = secciones.get(i);
            SeccionDTO s = seccionDTOs.get(i);
            seccion.setPreguntas(crearNuevasPreguntas(s.getPreguntas(), seccion, formulario));
        }

        return secciones;
    }

    private SeccionEntity crearSeccion(SeccionDTO dto, FormularioEntity formulario) {
        SeccionEntity seccion = new SeccionEntity();
        seccion.setFormulario(formulario);
        seccion.setNombre(dto.getNombre());
        seccion.setOrden(dto.getOrden());
        seccion.setFechaCreacion(LocalDateTime.now());
        seccion.setNivel(dto.getNivel());
        seccion.setEsEliminado(false);
        return seccion;
    }

    private List<PreguntaEntity> crearNuevasPreguntas(List<PreguntaDTO> preguntaDTOs, SeccionEntity seccion, FormularioEntity formulario) {
        if (preguntaDTOs == null || preguntaDTOs.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Integer, PreguntaEntity> tempIdToPregunta = new HashMap<>();

        List<PreguntaEntity> preguntas = preguntaDTOs.stream()
                .map(p -> crearPregunta(p, seccion, formulario, tempIdToPregunta))
                .collect(Collectors.toList());

        // Segunda pasada: asignar alternativas y padres
        for (int i = 0; i < preguntaDTOs.size(); i++) {
            PreguntaEntity pregunta = preguntas.get(i);
            PreguntaDTO p = preguntaDTOs.get(i);
            pregunta.setAlternativas(crearNuevasAlternativas(p.getAlternativas(), pregunta));
            if (p.getPreguntaParentId() != null) {
                PreguntaEntity padre = tempIdToPregunta.get(p.getPreguntaParentId());
                if (padre != null) {
                    pregunta.setPreguntaParent(padre);
                }
            }
        }

        return preguntas;
    }

    private PreguntaEntity crearPregunta(PreguntaDTO dto, SeccionEntity seccion, FormularioEntity formulario, Map<Integer, PreguntaEntity> tempMap) {
        PreguntaEntity pregunta = new PreguntaEntity();
        pregunta.setSeccion(seccion);
        pregunta.setFormulario(formulario);
        pregunta.setNombre(dto.getNombre());
        pregunta.setObligatorio(dto.getObligatorio());
        pregunta.setTipoPregunta(maestroPreguntaRepository.findById(dto.getTipoPreguntaId()).orElse(null));
        pregunta.setTipoCampo(maestroPreguntaRepository.findById(dto.getTipoCampoId()).orElse(null));
        pregunta.setOrden(dto.getOrden());
        pregunta.setCategoria(dto.getCategoria());
        pregunta.setEsEliminado(false);
        pregunta.setFechaCreacion(LocalDateTime.now());

        if (dto.getId() != null) {
            tempMap.put(dto.getId(), pregunta);
        }

        return pregunta;
    }

    private List<AlternativaEntity> crearNuevasAlternativas(List<AlternativaDTO> alternativaDTOs, PreguntaEntity pregunta) {
        if (alternativaDTOs == null || alternativaDTOs.isEmpty()) {
            return Collections.emptyList();
        }

        return alternativaDTOs.stream()
                .map(a -> crearAlternativa(a, pregunta))
                .collect(Collectors.toList());
    }

    private AlternativaEntity crearAlternativa(AlternativaDTO dto, PreguntaEntity pregunta) {
        AlternativaEntity alternativa = new AlternativaEntity();
        alternativa.setPregunta(pregunta);
        alternativa.setEtiqueta(dto.getEtiqueta());
        alternativa.setNombre(dto.getNombre());
        alternativa.setOrden(dto.getOrden());
        alternativa.setFechaCreacion(LocalDateTime.now());
        alternativa.setHabilitaInput(dto.getHabilitaInput());
        alternativa.setAyuda(dto.getAyuda());
        alternativa.setEsEliminado(false);
        return alternativa;
    }

    private void asignarJerarquiaSecciones(List<SeccionEntity> secciones, List<SeccionDTO> seccionDTOs) {
        if (seccionDTOs == null || seccionDTOs.isEmpty()) {
            return;
        }

        Map<Integer, SeccionEntity> tempIdToSeccion = new HashMap<>();
        for (int i = 0; i < secciones.size(); i++) {
            SeccionDTO s = seccionDTOs.get(i);
            if (s.getTempId() != null) {
                tempIdToSeccion.put(s.getTempId(), secciones.get(i));
            }
        }

        for (int i = 0; i < seccionDTOs.size(); i++) {
            SeccionDTO s = seccionDTOs.get(i);
            if (s.getSeccionNivelTempId() != null) {
                SeccionEntity seccion = secciones.get(i);
                SeccionEntity padre = tempIdToSeccion.get(s.getSeccionNivelTempId());
                if (padre != null) {
                    seccion.setSeccionNivel(padre);
                }
            }
        }
    }

    private void registrarAuditoriaModificacion(FormularioDTO estadoAnterior, FormularioDTO estadoNuevo, String titulo) {
        ObjectMapper objectMapper = new ObjectMapper();
        String estadoAnteriorJson = serializarEstado(objectMapper, estadoAnterior);
        String estadoNuevoJson = serializarEstado(objectMapper, estadoNuevo);

        logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(
                Constantes.MODULO_FORMULARIOS,
                Constantes.ACCION_ACTUALIZACION,
                "Modificación de formulario: " + titulo,
                "Modificación de datos principales, secciones, preguntas y alternativas",
                estadoNuevoJson,
                estadoAnteriorJson);
    }

    private String serializarEstado(ObjectMapper objectMapper, FormularioDTO dto) {
        try {
            return objectMapper.writeValueAsString(dto);
        } catch (Exception e) {
            throw new FormularioExcepcion("Error serializando auditoría", e);
        }
    }

}
