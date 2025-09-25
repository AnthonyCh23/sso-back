package org.core.otass.application.service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.core.otass.application.dto.ArchivoAdjuntoResponseDTO;

import org.core.otass.application.dto.SistemaListadoDTO;
import org.core.otass.application.dto.SistemaRegistrarDTO;
import org.core.otass.application.dto.SistemasDTO;
import org.core.otass.application.dto.SistemasEliminarDTO;
import org.core.otass.domain.exception.CuadrillaException;
import org.core.otass.infrastructure.persistence.entity.SistemaEntity;
import org.core.otass.infrastructure.persistence.repository.JpaSistemaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.EntityNotFoundException;

import org.core.otass.application.util.Constantes;
import org.core.otass.application.util.LogAuditoriaJson;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class SistemaService {

    @Value("${ftp.eps.path}")
    private String uploadPath;
    private final LogAuditoriaSeguridadService serviceAuditoria;
    private final JpaSistemaRepository jpaSistemaRepository;
    private final FtpService ftpService;

    List<String> columnas = List.of("id", "nombre", "descripcion", "url", "orden");
    public List<SistemaListadoDTO> listarSistemas(Integer epsId) {
        return jpaSistemaRepository.obtenerListaSistema(epsId);
    }

    public List<SistemaListadoDTO> listarSistemasPorUsuario(Integer epsId, Integer usuarioId) {
        return jpaSistemaRepository.obtenerListaSistemaPorUsuario(epsId, usuarioId);
    }

    public Page<SistemasDTO> obtenerSistemasPaginado(
        String nombre,
        String descripcion,
        String estado,
        Integer paginaActual, 
        Integer itemsPorPagina
    ) {
        Boolean esEliminado = null;
        if (estado.equals("1")) {
            esEliminado = true;
        }
        else if (estado.equals("0")) {
            esEliminado = false;
        }
        else {
            esEliminado = null;
        }
        Pageable pageable = PageRequest.of(paginaActual - 1, itemsPorPagina);
        return jpaSistemaRepository.obtenerSistemasPaginado(nombre, descripcion, esEliminado, pageable);
    }

    public List<SistemasDTO> obtenerSistemasSinPaginar() {
        return jpaSistemaRepository.obtenerSistemasSinPaginar();
    }

    public int eliminarSistema(SistemasEliminarDTO request) {

        // Recuperamos los valores actuales del sistema
        SistemaEntity sistemaValorAnterior = jpaSistemaRepository.findById(request.getSistema())
            .orElseThrow(() -> new EntityNotFoundException("No se encontro el sistema"));
        String valorAnterior = LogAuditoriaJson.extraerCamposComoJson(sistemaValorAnterior, columnas);

        // Eliminamos el registro
        Integer lineasAfectadas = jpaSistemaRepository.eliminarSistema(request.getSistema(), request.getUsuarioReg());

        // Registramos en el Log
        serviceAuditoria.registrarAuditoriaMaestroSeguridad(
            Constantes.MODULO_SEG_SISTEMAS, 
            Constantes.ACCION_SEG_ELIMINACION, 
            "Eliminación de Sistema: " + sistemaValorAnterior.getNombre(), 
            "", 
            "", 
            valorAnterior
        );

        return lineasAfectadas;
    }

    public SistemaListadoDTO registrarSistema(SistemaRegistrarDTO request) {

        Integer codigo = jpaSistemaRepository.obtenerUltimoIdSistema();
        SistemaEntity sistema = new SistemaEntity();
        sistema.setNombre(request.getNombre());
        sistema.setDescripcion(request.getDescripcion());
        sistema.setCodigo(Integer.toString(codigo));
        sistema.setUrl(request.getUrl());
        sistema.setOrden(request.getOrden());
        sistema.setTipoVersion(1);
        sistema.setLogo(request.getLogo());
        sistema.setUsuarioRegistraId(request.getUsuario());
        sistema.setUsuarioModificaId(request.getUsuario());
        sistema.setEsEliminado(false);
        sistema.setFechaCreacion(LocalDateTime.now());
        sistema.setFechaModificacion(LocalDateTime.now());
        SistemaEntity saved = jpaSistemaRepository.save(sistema);

        String nuevoValor = LogAuditoriaJson.extraerCamposComoJson(saved, columnas);
        serviceAuditoria.registrarAuditoriaMaestroSeguridad(
            Constantes.MODULO_SEG_SISTEMAS, 
            Constantes.ACCION_SEG_CREACION, 
            "Creación de sistema: " + saved.getNombre(), 
            "", 
            nuevoValor, 
            ""
        );
        return new SistemaListadoDTO(
            saved.getId(),
            saved.getNombre(),
            saved.getDescripcion(),
            saved.getUrl()
        );
    }

    public String guardarImagen(MultipartFile file) {
        try {
            String nombreOriginal = file.getOriginalFilename();
            String nombreFinal = UUID.randomUUID() + "-" + nombreOriginal;
            ftpService.uploadFile(uploadPath, nombreFinal, file.getInputStream());
            return nombreFinal;
        } catch (Exception e) {
            return "";
        }
    }

    public ArchivoAdjuntoResponseDTO recuperarArchivoBase64(String nombreArchivo) {
        try {
            ArchivoAdjuntoResponseDTO adjunto = new ArchivoAdjuntoResponseDTO();
            String archivoAdjunto = ftpService.downloadFileAsBase64(uploadPath, nombreArchivo);
            adjunto.setArchivoBase64(archivoAdjunto);
            return adjunto;

        } catch (IOException e) {
            throw new CuadrillaException("Error descargando imagen del FTP: " + nombreArchivo, e);
        }
    }

    public Integer editarSistema(SistemaRegistrarDTO request) {
        try {
            // Cabeceras a recuperar para el log de auditoria
            List<String> cabeceras = columnas;

            // Recuperamos los valores actuales del registro
            SistemaEntity sistemaValorAnterior = jpaSistemaRepository.findById(request.getId())
                .orElseThrow(() -> new EntityNotFoundException("No se encontro el sistema"));
            String valorAnterior = LogAuditoriaJson.extraerCamposComoJson(sistemaValorAnterior, cabeceras);

            // Editamos los datos del sistema
            Integer lineasAfectadas = jpaSistemaRepository.editarSistema(
                request.getId(),
                request.getNombre(),
                request.getDescripcion(),
                request.getUrl(),
                request.getOrden(),
                request.getLogo(),
                request.getUsuario(),
                !request.getEstado()
            );

            // Registramos los nuevos valores para el log de auditoria
            SistemaEntity sistemaValorNuevo = new SistemaEntity();
            sistemaValorNuevo.setNombre(request.getNombre());
            sistemaValorNuevo.setDescripcion(request.getDescripcion());
            sistemaValorNuevo.setUrl(request.getUrl());
            sistemaValorNuevo.setOrden(request.getOrden());
            String valorNuevo = LogAuditoriaJson.extraerCamposComoJson(sistemaValorNuevo, cabeceras);

            // Registramos en el log se auditoria seguridad
            serviceAuditoria.registrarAuditoriaMaestroSeguridad(
                Constantes.MODULO_SEG_SISTEMAS, 
                Constantes.ACCION_SEG_ACTUALIZACION, 
                "Modificación de sistema: " + sistemaValorNuevo.getNombre(), 
                "", 
                valorNuevo, 
                valorAnterior
            );

            return lineasAfectadas;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return 0;
        }
    }

    public Boolean yaExisteSistemaConNombre(SistemaRegistrarDTO request){
        return !jpaSistemaRepository.existsSistema(request.getNombre(), request.getId()).isEmpty();   
    }






}