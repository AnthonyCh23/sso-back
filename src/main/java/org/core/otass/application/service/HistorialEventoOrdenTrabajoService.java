package org.core.otass.application.service;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.core.otass.application.dto.DatosCuadrillaAtendidoDTO;
import org.core.otass.application.dto.EventoMovilOrdenCuadrilaResponseDTO;
import org.core.otass.application.dto.EventoMovilRequestDTO;
import org.core.otass.application.dto.EventoMovilResponseDTO;
import org.core.otass.application.dto.OrdenTrabajoMovilDTO;
import org.core.otass.application.dto.RegistrarGeolocalizacionDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.domain.exception.HistorialEventoOrdenTrabajoException;
import org.core.otass.infrastructure.config.security.JwtAuthenticatedUser;
import org.core.otass.infrastructure.persistence.entity.AdjuntoHistorialEventoOrdenTrabajoEntity;
import org.core.otass.infrastructure.persistence.entity.CuadrillaOrdenEntity;
import org.core.otass.infrastructure.persistence.entity.EventoEntity;
import org.core.otass.infrastructure.persistence.entity.HistorialEventoOrdenTrabajoEntity;
import org.core.otass.infrastructure.persistence.entity.OrdenTrabajoEntity;
import org.core.otass.infrastructure.persistence.entity.UsuarioEntity;
import org.core.otass.infrastructure.persistence.repository.JpaAdjuntoHistorialEventoOrdenTrabajoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaCuadrillaRepository;
import org.core.otass.infrastructure.persistence.repository.JpaEventoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaHistorialEventoOrdenTrabajoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaOrdenTrabajoCuadrillaRepository;
import org.core.otass.infrastructure.persistence.repository.JpaOrdenTrabajoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaUsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HistorialEventoOrdenTrabajoService {

    @Value("${ftp.evidencias.path}")
    private String ftpPathEvidencias;


    private final JpaHistorialEventoOrdenTrabajoRepository historialEventoRepository;
    private final JpaAdjuntoHistorialEventoOrdenTrabajoRepository adjuntoHistorialEventoRepository;
    private final JpaUsuarioRepository usuarioRepository;
    private final EventoService eventoService;
    private final FtpService ftpService;
    private final JpaOrdenTrabajoRepository jpaOrdenTrabajoRepository;
    private final HistorialGeolocalizacionService geolocalizacionService;
    private final JpaEventoRepository eventoRepository;
    private final JpaCuadrillaRepository jpaCuadrillaRepository;
    private final JpaOrdenTrabajoCuadrillaRepository jpaOrdenTrabajoCuadrillaRepository;
    private final OrdenTrabajoService ordenTrabajoService;

    public List<EventoMovilResponseDTO> obtenerListaEventos(Integer ordenTrabajoId, Integer cuadrillaId,
            String identificador) {
        Integer usuarioId = JwtAuthenticatedUser.getIdUsuario();
        Integer epsId = usuarioRepository.obtenerEpsIdPorUsuarioId(usuarioId).orElse(null);
        return historialEventoRepository.obtenerEventosPorOrdenTrabajo(epsId, identificador, ordenTrabajoId,
                cuadrillaId);
    }

    public EventoMovilOrdenCuadrilaResponseDTO obtenerListaEventosOrdenesPorCuadrilla() {
        EventoMovilOrdenCuadrilaResponseDTO response = new EventoMovilOrdenCuadrilaResponseDTO();

        Integer usuarioId = JwtAuthenticatedUser.getIdUsuario();
        UsuarioEntity usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new HistorialEventoOrdenTrabajoException("No se encontró el usuario"));
        CuadrillaOrdenEntity cuadrilla = jpaCuadrillaRepository
                .findTopByEncargado_CorreoNotificacionAndEps_IdAndEsEliminadoFalseOrderByIdDesc(usuario.getEmail(), usuario.getEpsId())
                .orElseThrow(() -> new HistorialEventoOrdenTrabajoException("No se encontró la cuadrilla para el correo y EPS indicados"));
        response.setCuadrillaId(cuadrilla.getId());
        response.setCuadrillaNombre(cuadrilla.getNombreCuadrilla());

        LocalDate hoy = LocalDate.now();
        LocalDateTime inicioDelDia = hoy.atStartOfDay();
        LocalDateTime finDelDia = hoy.atTime(LocalTime.MAX);

        List<String> numeroOrdenes = jpaOrdenTrabajoCuadrillaRepository.obtenerNumeroOrdenPorCuadrillaId(cuadrilla.getId(), inicioDelDia, finDelDia);
        List<OrdenTrabajoMovilDTO> ordenes = new ArrayList<>();
        for(String numeroOrden : numeroOrdenes){
            ordenes.add(ordenTrabajoService.obtenerPorNumeroOrdenMovil(numeroOrden, usuario.getEpsId()));
        }
        response.setOrdenes(ordenes);

        return response;
    }

    public DatosCuadrillaAtendidoDTO obtenerDatosCuadrillaAtendido(Integer ordenTrabajoId) {
        if (ordenTrabajoId == null) {
            throw new HistorialEventoOrdenTrabajoException("El ID de orden de trabajo no puede ser nulo.");
        }

          return historialEventoRepository
        .obtenerDatosCuadrillaAtendidoOrdenado(ordenTrabajoId)
        .stream()
        .findFirst()
        .orElse(null); 
    }

    public HistorialEventoOrdenTrabajoEntity registrarHistorialEvento(EventoMovilRequestDTO request) {

        List<EventoMovilResponseDTO> evento = eventoService.obtenerEventosMovil(request.getIdentificador(),
                request.getCodigo());
        if (evento.isEmpty()) {
            throw new HistorialEventoOrdenTrabajoException("Nos se encontro el evento");
        }
        Integer eventoId = evento.get(0).getId();

        EventoEntity eventoEntity = eventoRepository.findById(eventoId)
            .orElseThrow(() -> new HistorialEventoOrdenTrabajoException("No se encontró el evento"));

        Integer usuarioId = JwtAuthenticatedUser.getIdUsuario();
        HistorialEventoOrdenTrabajoEntity nuevaEntidad = new HistorialEventoOrdenTrabajoEntity();
        nuevaEntidad.setOrdenTrabajoId(request.getOrdenTrabajoId());
        nuevaEntidad.setUsuarioRegistraId(usuarioId);
        nuevaEntidad.setUsuarioModificaId(usuarioId);
        nuevaEntidad.setEventoId(eventoEntity);
        nuevaEntidad.setMotivo(request.getMotivo());
        nuevaEntidad.setCuadrillaId(request.getCuadrillaId());
        nuevaEntidad.setFechaCreacion(request.getFechaMarcacion());
        nuevaEntidad.setLatitud(request.getLatitud());
        nuevaEntidad.setLongitud(request.getLongitud());

        return historialEventoRepository.save(nuevaEntidad);
    }

    public void guardarAdjuntos(List<MultipartFile> archivos,
            HistorialEventoOrdenTrabajoEntity historialEventoOrdenTrabajo, Integer epsId) {

        for (MultipartFile archivo : archivos) {
            try {
                String originalFilename = archivo.getOriginalFilename();
                String extension = Objects.requireNonNull(originalFilename)
                        .substring(originalFilename.lastIndexOf('.') + 1);

                OrdenTrabajoEntity orden = jpaOrdenTrabajoRepository
                        .findByIdAndEps_IdAndEsEliminadoFalse(historialEventoOrdenTrabajo.getOrdenTrabajoId(), epsId);

                String nombreSinExtension = originalFilename.substring(0, originalFilename.lastIndexOf('.'));
                String nombreFinal = String.format("%s_%d%s.%s", nombreSinExtension, epsId, orden.getNumeroOrden(), extension);

                if (archivo.isEmpty()) {
                    throw new HistorialEventoOrdenTrabajoException("Archivo vacío o nulo: " + archivo.getOriginalFilename());
                }

                ftpService.uploadFile(ftpPathEvidencias, nombreFinal, archivo.getInputStream());

                AdjuntoHistorialEventoOrdenTrabajoEntity adjunto = new AdjuntoHistorialEventoOrdenTrabajoEntity();
                adjunto.setHistorialEvento(historialEventoOrdenTrabajo);
                adjunto.setFormato(extension);
                adjunto.setArchivo(nombreFinal);
                adjunto.setFechaCreacion(historialEventoOrdenTrabajo.getFechaCreacion());
                adjunto.setEsEliminado(false);
                adjuntoHistorialEventoRepository.save(adjunto);

            } catch (IOException e) {
                throw new HistorialEventoOrdenTrabajoException("Error al subir imagen: " + archivo.getOriginalFilename(), e);
            }
        }
    }

    public void procesarEvento(EventoMovilRequestDTO request) {
        Optional<EventoEntity> eventoOpt = eventoRepository.findByEps_IdAndIdentificadorAndCodigo(
                request.getEpsId(), request.getIdentificador(), request.getCodigo());

        eventoOpt.ifPresent(evento -> {
            if (Constantes.CODIGO_EVENTO_MOVIL_REGISTRO_GEOREFERENCIA.equals(evento.getCodigo())) {
                registrarGeolocalizacion(request);
            }
        });
    }

    private void registrarGeolocalizacion(EventoMovilRequestDTO request) {
        RegistrarGeolocalizacionDTO dto = new RegistrarGeolocalizacionDTO();
        dto.setnEpsId(request.getEpsId());
        dto.setnOrdenTrabajoId(request.getOrdenTrabajoId());
        dto.setnUsuarioRegistraId(request.getUsuarioRegistraId());
        dto.setnLatitud(request.getLatitud());
        dto.setnLongitud(request.getLongitud());
        dto.setcComentarioCaptura(request.getMotivo());

        geolocalizacionService.registrarGeolocalizacion(dto);
    }

    public void guardarEvidenciasSiExisten(List<MultipartFile> evidencias,
                                            HistorialEventoOrdenTrabajoEntity registro,
                                            Integer epsId) {
        if (evidencias == null || evidencias.isEmpty()) {
            return;
        }
        guardarAdjuntos(evidencias, registro, epsId);
    }
}
