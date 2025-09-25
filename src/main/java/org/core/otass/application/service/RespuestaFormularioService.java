package org.core.otass.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.core.otass.application.dto.AdjuntoRespuestaPreguntasDTO;
import org.core.otass.application.dto.ConsultaFormularioRespuestaDTO;
import org.core.otass.application.dto.RespuestaAlternativaConsultaDTO;
import org.core.otass.application.dto.RespuestaFormularioConsultaDTO;
import org.core.otass.application.dto.RespuestaFormularioDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.domain.exception.RespuestaFormularioException;
import org.core.otass.infrastructure.config.security.JwtAuthenticatedUser;
import org.core.otass.infrastructure.persistence.entity.*;
import org.core.otass.infrastructure.persistence.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Value;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RespuestaFormularioService {

    @Value("${ftp.formulario.path}")
    private String formularioFtpPath;
    private final JpaRespuestaFormularioRepository respuestaFormularioRepository;
    private final JpaOrdenTrabajoRepository ordenTrabajoRepository;
    private final JpaFormularioRepository formularioRepository;
    private final JpaPreguntaRepository preguntaRepository;
    private final JpaAlternativaRepository alternativaRepository;
    private final JpaCuadrillaRepository cuadrillaRepository;
    private final JpaUsuarioRepository usuarioRepository;
    private final JpaFormularioOrdenTrabajoRepository formularioOrdenTrabajoRepository;
    private final FtpService ftpService;
    private final JpaAdjuntoRespuestaPreguntaFormularioRepository adjuntoRepository;
    private final LogAuditoriaAccionesService logAuditoriaAccionesService;

    @Transactional
    public List<RespuestaFormularioEntity> guardarRespuestas(RespuestaFormularioDTO dto) {
        OrdenTrabajoEntity orden = ordenTrabajoRepository.findById(dto.getIdOrdenTrabajo())
                .orElseThrow(() -> new EntityNotFoundException(Constantes.ORDEN_TRABAJO_NO_ENCONTRADA));

        FormularioEntity formulario = formularioRepository.findById(dto.getIdFormulario())
                .orElseThrow(() -> new EntityNotFoundException(Constantes.FORMULARIO_NO_ENCONTRADO));

        Integer idUsuario = JwtAuthenticatedUser.getIdUsuario();
        UsuarioEntity usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new EntityNotFoundException(Constantes.USUARIO_NO_ENCONTRADO));

        // Crear y guardar FormularioOrdenTrabajo
        FormularioOrdenTrabajoEntity formularioOrden = new FormularioOrdenTrabajoEntity();
        formularioOrden.setFormulario(formulario);
        formularioOrden.setTipoActividadId(1);
        formularioOrden.setTipoOrdenTrabajo(orden.getTipoServicio());
        formularioOrden.setUsuarioRegistraId(usuario);
        formularioOrden.setFechaCreacion(LocalDateTime.now());
        formularioOrden.setOrdenTrabajo(orden);
        formularioOrden.setEstado(dto.getEstadoFormulario());

        formularioOrdenTrabajoRepository.save(formularioOrden);

        List<RespuestaFormularioEntity> respuestas = dto.getRespuestas().stream()
                .flatMap(r -> {
                    // Si hay alternativas, se guarda una respuesta por cada una
                    if (r.getAlternativas() != null && !r.getAlternativas().isEmpty()) {
                         return r.getAlternativas().stream().map(alt -> {
                            RespuestaFormularioEntity entity = new RespuestaFormularioEntity();
                            entity.setOrdenTrabajo(orden);
                            entity.setFormulario(formulario);
                            entity.setPregunta(preguntaRepository.findById(r.getIdPregunta()).orElse(null));
                            entity.setAlternativa(alternativaRepository.findById(alt.getIdAlternativa()).orElse(null));
                            entity.setCuadrilla(cuadrillaRepository.findById(r.getIdCuadrilla()).orElse(null));
                            entity.setValor(alt.getValor());
                            entity.setCompleto(true);
                            entity.setFechaCreacion(LocalDateTime.now());
                            entity.setUsuarioRegistra(usuario);
                            entity.setEsEliminado(false);
                            return entity;
                        });
                    } else {
                        // Si no hay alternativas, pero hay texto, se guarda una sola entrada
                        RespuestaFormularioEntity entity = new RespuestaFormularioEntity();
                        entity.setOrdenTrabajo(orden);
                        entity.setFormulario(formulario);
                        entity.setPregunta(preguntaRepository.findById(r.getIdPregunta()).orElse(null));
                        entity.setAlternativa(null);
                        entity.setCuadrilla(cuadrillaRepository.findById(r.getIdCuadrilla()).orElse(null));
                        entity.setValor(r.getValor());
                        entity.setCompleto(true);
                        entity.setFechaCreacion(LocalDateTime.now());
                        entity.setUsuarioRegistra(usuario);
                        entity.setEsEliminado(false);
                        return java.util.stream.Stream.of(entity);
                    }
                }).toList();

        respuestaFormularioRepository.saveAll(respuestas);

                 // Auditoría
        logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(
                Constantes.MODULO_CIERREMANUAL,
                Constantes.ACCION_CREACION,
                "Registro de respuesta de formulario: " + formulario.getTitulo() + " para la orden de trabajo: " + orden.getNumeroOrden(),
                "",
                "",
                "");


        return respuestas;
    }

    @Transactional
    public void editarRespuestas(RespuestaFormularioDTO dto) {
        OrdenTrabajoEntity orden = ordenTrabajoRepository.findById(dto.getIdOrdenTrabajo())
                .orElseThrow(() -> new EntityNotFoundException(Constantes.ORDEN_TRABAJO_NO_ENCONTRADA));

        FormularioEntity formulario = formularioRepository.findById(dto.getIdFormulario())
                .orElseThrow(() -> new EntityNotFoundException(Constantes.FORMULARIO_NO_ENCONTRADO));

        Integer idUsuario = JwtAuthenticatedUser.getIdUsuario();
        UsuarioEntity usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new EntityNotFoundException(Constantes.USUARIO_NO_ENCONTRADO));

        // Eliminar respuestas anteriores del mismo formulario, orden y usuario
        List<RespuestaFormularioEntity> existentes = respuestaFormularioRepository
                .findByOrdenTrabajoAndFormulario(orden, formulario);
        respuestaFormularioRepository.deleteAll(existentes);

        // Guardar las nuevas respuestas como en guardarRespuestas
        List<RespuestaFormularioEntity> nuevasRespuestas = dto.getRespuestas().stream()
                .flatMap(r -> {
                    if (r.getAlternativas() != null && !r.getAlternativas().isEmpty()) {
                        return r.getAlternativas().stream().map(alt -> {
                            RespuestaFormularioEntity entity = new RespuestaFormularioEntity();
                            entity.setOrdenTrabajo(orden);
                            entity.setFormulario(formulario);
                            entity.setPregunta(preguntaRepository.findById(r.getIdPregunta()).orElse(null));
                            entity.setAlternativa(alternativaRepository.findById(alt.getIdAlternativa()).orElse(null));
                            entity.setCuadrilla(cuadrillaRepository.findById(r.getIdCuadrilla()).orElse(null));
                            entity.setValor(alt.getValor());
                            entity.setCompleto(true);
                            entity.setFechaCreacion(LocalDateTime.now());
                            entity.setUsuarioRegistra(usuario);
                            entity.setEsEliminado(false);
                            return entity;
                        });
                    } else {
                        RespuestaFormularioEntity entity = new RespuestaFormularioEntity();
                        entity.setOrdenTrabajo(orden);
                        entity.setFormulario(formulario);
                        entity.setPregunta(preguntaRepository.findById(r.getIdPregunta()).orElse(null));
                        entity.setAlternativa(null);
                        entity.setCuadrilla(cuadrillaRepository.findById(r.getIdCuadrilla()).orElse(null));
                        entity.setValor(r.getValor());
                        entity.setCompleto(true);
                        entity.setFechaCreacion(LocalDateTime.now());
                        entity.setUsuarioRegistra(usuario);
                        entity.setEsEliminado(false);
                        return java.util.stream.Stream.of(entity);
                    }
                }).toList();

        respuestaFormularioRepository.saveAll(nuevasRespuestas);

        // También puedes actualizar el estado del FormularioOrdenTrabajo si se envía en
        // el DTO
        FormularioOrdenTrabajoEntity formularioOrden = formularioOrdenTrabajoRepository
                .findByOrdenTrabajoAndFormulario(orden, formulario)
                .orElseThrow(() -> new EntityNotFoundException(Constantes.FORMULARIO_ORDEN_NO_ENCONTRADO));

        formularioOrden.setEstado(dto.getEstadoFormulario());
        formularioOrden.setUsuarioModificaId(usuario);
        formularioOrden.setFechaModificacion(LocalDateTime.now());

        formularioOrdenTrabajoRepository.save(formularioOrden);
    }

    @Transactional
    public List<RespuestaFormularioEntity> editarRespuestasConRetorno(RespuestaFormularioDTO dto) {
        OrdenTrabajoEntity orden = ordenTrabajoRepository.findById(dto.getIdOrdenTrabajo())
                .orElseThrow(() -> new EntityNotFoundException(Constantes.ORDEN_TRABAJO_NO_ENCONTRADA));

        FormularioEntity formulario = formularioRepository.findById(dto.getIdFormulario())
                .orElseThrow(() -> new EntityNotFoundException(Constantes.FORMULARIO_NO_ENCONTRADO));

        Integer idUsuario = JwtAuthenticatedUser.getIdUsuario();
        UsuarioEntity usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new EntityNotFoundException(Constantes.USUARIO_NO_ENCONTRADO));

         // Eliminar lógicamente respuestas anteriores
        List<RespuestaFormularioEntity> existentes = respuestaFormularioRepository
                .findByOrdenTrabajoAndFormulario(orden, formulario);

        for (RespuestaFormularioEntity r : existentes) {
            r.setEsEliminado(true);
            r.setFechaModificacion(LocalDateTime.now());
            r.setUsuarioModifica(usuario);
        }
        respuestaFormularioRepository.saveAll(existentes);

        // Guardar las nuevas respuestas como en guardarRespuestas
        List<RespuestaFormularioEntity> nuevasRespuestas = dto.getRespuestas().stream()
                .flatMap(r -> {
                    if (r.getAlternativas() != null && !r.getAlternativas().isEmpty()) {
                        return r.getAlternativas().stream().map(alt -> {
                            RespuestaFormularioEntity entity = new RespuestaFormularioEntity();
                            entity.setOrdenTrabajo(orden);
                            entity.setFormulario(formulario);
                            entity.setPregunta(preguntaRepository.findById(r.getIdPregunta()).orElse(null));
                            entity.setAlternativa(alternativaRepository.findById(alt.getIdAlternativa()).orElse(null));
                            entity.setCuadrilla(cuadrillaRepository.findById(r.getIdCuadrilla()).orElse(null));
                            entity.setValor(alt.getValor());
                            entity.setCompleto(true);
                            entity.setFechaCreacion(LocalDateTime.now());
                            entity.setUsuarioRegistra(usuario);
                            entity.setEsEliminado(false);
                            return entity;
                        });
                    } else {
                        RespuestaFormularioEntity entity = new RespuestaFormularioEntity();
                        entity.setOrdenTrabajo(orden);
                        entity.setFormulario(formulario);
                        entity.setPregunta(preguntaRepository.findById(r.getIdPregunta()).orElse(null));
                        entity.setAlternativa(null);
                        entity.setCuadrilla(cuadrillaRepository.findById(r.getIdCuadrilla()).orElse(null));
                        entity.setValor(r.getValor());
                        entity.setCompleto(true);
                        entity.setFechaCreacion(LocalDateTime.now());
                        entity.setUsuarioRegistra(usuario);
                        entity.setEsEliminado(false);
                        return java.util.stream.Stream.of(entity);
                    }
                }).toList();

        respuestaFormularioRepository.saveAll(nuevasRespuestas);

        // Actualiza el estado del FormularioOrdenTrabajo si se envía en el DTO
        FormularioOrdenTrabajoEntity formularioOrden = formularioOrdenTrabajoRepository
                .findByOrdenTrabajoAndFormulario(orden, formulario)
                .orElseThrow(() -> new EntityNotFoundException(Constantes.FORMULARIO_ORDEN_NO_ENCONTRADO));

        formularioOrden.setEstado(dto.getEstadoFormulario());
        formularioOrden.setUsuarioModificaId(usuario);
        formularioOrden.setFechaModificacion(LocalDateTime.now());

        formularioOrdenTrabajoRepository.save(formularioOrden);

        return nuevasRespuestas;
    }

    public void guardarAdjuntosRespuesta(List<MultipartFile> archivos, RespuestaFormularioEntity respuesta) {
    int correlativo = 1;

    for (MultipartFile archivo : archivos) {
        try {
            String originalFilename = archivo.getOriginalFilename();
            String extension = Objects.requireNonNull(originalFilename)
                    .substring(originalFilename.lastIndexOf('.') + 1);
            int year = LocalDateTime.now().getYear();
            String nombreFinal = String.format("%d%05d%04d.%s", year, respuesta.getId(), correlativo++, extension);

            if (archivo == null || archivo.isEmpty()) {
                throw new RespuestaFormularioException(Constantes.ARCHIVO_NULO_O_VACIO + originalFilename);
            }
            ftpService.uploadFile(formularioFtpPath, nombreFinal, archivo.getInputStream());

            AdjuntoRespuestaPreguntaFormularioEntity entity = new AdjuntoRespuestaPreguntaFormularioEntity();
            entity.setRespuestaFormulario(respuesta);
            entity.setFormato(extension);
            entity.setArchivo(nombreFinal);
            entity.setNombreOriginalArchivo(originalFilename);
            entity.setFechaCreacion(LocalDateTime.now());
            entity.setEsEliminado(false);
            adjuntoRepository.save(entity);

        } catch (IOException e) {
            throw new RespuestaFormularioException(Constantes.ERROR_SUBIR_ARCHIVO + archivo.getOriginalFilename(), e);
        }
    }
}

    public void eliminarAdjuntosAnteriores(RespuestaFormularioEntity respuesta) {
        List<AdjuntoRespuestaPreguntaFormularioEntity> adjuntos = adjuntoRepository.findByRespuestaFormularioAndEsEliminadoFalse(respuesta);

        for (AdjuntoRespuestaPreguntaFormularioEntity adjunto : adjuntos) {
            // Elimina físicamente el archivo del FTP
            ftpService.deleteFile(formularioFtpPath, adjunto.getArchivo()); 

            // Eliminación lógica
            adjunto.setEsEliminado(true);
            adjunto.setFechaModificacion(LocalDateTime.now());
            adjuntoRepository.save(adjunto);
        }
    }


    public ConsultaFormularioRespuestaDTO obtenerRespuestas(Integer idOrdenTrabajo, Integer idFormulario) {
        List<RespuestaFormularioEntity> respuestas = respuestaFormularioRepository
                .findByOrdenTrabajoIdAndFormularioIdAndEsEliminadoFalse(idOrdenTrabajo, idFormulario);

        if (respuestas.isEmpty()) {
            throw new EntityNotFoundException(
                    Constantes.RESPUESTAS_NO_ENCONTRADAS + " para la orden de trabajo: " + idOrdenTrabajo + " y formulario: " + idFormulario);
        }

        // Obtener todos los adjuntos relacionados a las respuestas
        List<AdjuntoRespuestaPreguntaFormularioEntity> adjuntos = adjuntoRepository
                .findByRespuestaFormularioInAndEsEliminadoFalse(respuestas);

        // Mapear los adjuntos por respuesta ID
        Map<Integer, List<AdjuntoRespuestaPreguntaFormularioEntity>> adjuntosPorRespuesta = adjuntos.stream()
                .collect(Collectors.groupingBy(a -> a.getRespuestaFormulario().getId()));

        // Agrupar respuestas por pregunta
        Map<Integer, List<RespuestaFormularioEntity>> agrupadas = respuestas.stream()
                .collect(Collectors.groupingBy(r -> r.getPregunta().getId()));

        List<RespuestaFormularioConsultaDTO> listaDto = agrupadas.entrySet().stream()
                .map(entry -> {
                    Integer idPregunta = entry.getKey();
                    List<RespuestaFormularioEntity> respuestasPregunta = entry.getValue();

                    List<RespuestaAlternativaConsultaDTO> alternativas = respuestasPregunta.stream()
                        .filter(r -> r.getAlternativa() != null)
                        .map(r -> new RespuestaAlternativaConsultaDTO(
                                r.getAlternativa().getId(),
                                r.getValor() // este es el texto ingresado por esa alternativa
                        ))
                        .toList();


                    // Obtener adjuntos de todas las respuestas asociadas a esta pregunta
                    List<AdjuntoRespuestaPreguntasDTO> adjuntosDTO = respuestasPregunta.stream()
                            .flatMap(r -> {
                                List<AdjuntoRespuestaPreguntaFormularioEntity> adjuntosRespuesta = adjuntosPorRespuesta
                                        .getOrDefault(r.getId(), List.of());
                                return adjuntosRespuesta.stream().map(adj -> {
                                    AdjuntoRespuestaPreguntasDTO dto = new AdjuntoRespuestaPreguntasDTO();
                                    dto.setId(adj.getId());
                                    dto.setNombreArchivo(adj.getNombreOriginalArchivo());
                                    // Base64 opcional:
                                    try {
                                        String base64 = ftpService.downloadFileAsBase64(formularioFtpPath,
                                                adj.getArchivo());
                                        dto.setArchivoBase64(base64);
                                    } catch (IOException e) {
                                        log.error("Error al obtener archivo adjunto: {}", adj.getArchivo(), e);
                                        dto.setArchivoBase64(null);
                                    }
                                    return dto;
                                });
                            })
                            .toList();

                    return new RespuestaFormularioConsultaDTO(idPregunta, alternativas,  respuestasPregunta.get(0).getAlternativa() == null ? respuestasPregunta.get(0).getValor() : null, adjuntosDTO);
                })
                .toList();

        // Obtener estado del formulario
        FormularioOrdenTrabajoEntity formOrden = formularioOrdenTrabajoRepository
                .findByOrdenTrabajoIdAndFormularioId(idOrdenTrabajo, idFormulario)
                .orElseThrow(() -> new EntityNotFoundException(Constantes.FORMULARIO_ORDEN_NO_ENCONTRADO));

        return new ConsultaFormularioRespuestaDTO(
                idOrdenTrabajo,
                idFormulario,
                formOrden.getEstado(),
                listaDto);
    }

}
