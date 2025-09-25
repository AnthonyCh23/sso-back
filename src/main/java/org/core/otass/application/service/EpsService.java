package org.core.otass.application.service;

import org.core.otass.application.dto.ArchivoAdjuntoResponseDTO;
import org.core.otass.application.dto.EpsDTO;
import org.core.otass.application.dto.EpsRequestDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.application.util.LogAuditoriaJson;
import org.core.otass.domain.exception.CuadrillaException;
import org.core.otass.domain.exception.FtpUploadException;
import org.core.otass.infrastructure.persistence.entity.EpsEntity;
import org.core.otass.infrastructure.persistence.repository.JpaEpsRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
@RequiredArgsConstructor
public class EpsService {

    @Value("${ftp.eps.path}")
    private String epsFtpPath;

    private final LogAuditoriaSeguridadService logAuditoriaSeguridadService;
    private final JpaEpsRepository jpaEpsRepository;
    private final FtpService ftpService;

    List<String> campos = List.of("id", "nombre", "codigo", "sigla", "representante", "direccionFiscal", "direccionComercial", "telefono", "website", "email", "paleta", "logo", "logoMini", "imagen", "esEliminado");

    public Integer registrarEps(EpsRequestDTO request, MultipartFile logoFile, MultipartFile logoColapsFile, MultipartFile imagenFile) {

        // Obtener el id del ultimo registro para generar el código
        Integer ultimoId = jpaEpsRepository.obtenerUltimoId();

        // Guardar los archivos adjuntos y obtener sus nombres
        String nombreLogoAdjunto = "";
        String nombreMiniLogoAdjunto = "";
        String nombreImagenAdjunto = "";
        if (logoFile != null) {
            nombreLogoAdjunto = guardarAdjuntosEps(logoFile, ultimoId, "Logo-");
        }
        if (logoColapsFile != null) {
            nombreMiniLogoAdjunto = guardarAdjuntosEps(logoColapsFile, ultimoId, "Mini-");
        }
        if (imagenFile != null) {
            nombreImagenAdjunto = guardarAdjuntosEps(imagenFile, ultimoId, "Imagen-");
        }

        // Registrar la EPS en la base de datos
        EpsEntity eps = new EpsEntity();
        eps.setNombre(request.getNombre());
        eps.setCodigo(request.getCodigo());
        eps.setSigla(request.getSiglas());
        eps.setLogo(nombreLogoAdjunto);
        eps.setLogoMini(nombreMiniLogoAdjunto);
        eps.setImagen(nombreImagenAdjunto);
        eps.setEsEliminado(false);
        eps.setUsuarioRegistraId(request.getUsuarioId());
        eps.setFechaCreacion(LocalDateTime.now());
        eps.setRepresentante(request.getRepresentante());
        eps.setDireccionFiscal(request.getDireccionFiscal());
        eps.setDireccionComercial(request.getDireccionComercial());
        eps.setTelefono(request.getTelefono());
        eps.setWebsite(request.getWebsite());
        eps.setEmail(request.getEmail());
        eps.setPaleta(request.getPaleta());
        EpsEntity saved = jpaEpsRepository.save(eps);

        String valorNuevo = LogAuditoriaJson.extraerCamposComoJson(
            saved, 
            campos
        );

        logAuditoriaSeguridadService.registrarAuditoriaMaestroSeguridad(
            Constantes.MODULO_SEG_EMPRESAS, 
            Constantes.ACCION_SEG_CREACION, 
            "Creacion de EPS: " + saved.getNombre(), 
            "", 
            valorNuevo,
            "" 
        );

        return 200;
    }

    public String guardarAdjuntosEps(MultipartFile file, Integer registroId, String tipo) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("El archivo no puede ser nulo o vacío");
        }

        try {
            String originalFileName = file.getOriginalFilename();
            String extension = Objects.requireNonNull(originalFileName)
                    .substring(originalFileName.lastIndexOf('.') + 1);

            int year = LocalDateTime.now().getYear();
            int correlativo = 1;

            String nombreFinal = String.format("%s_%d%05d%04d.%s",
                    tipo, year, registroId, correlativo, extension);

            ftpService.uploadFile(epsFtpPath, nombreFinal, file.getInputStream());
            return nombreFinal;

        } catch (IOException e) {
            log.error("Error al subir archivo '{}' al FTP", file.getOriginalFilename(), e);
            throw new FtpUploadException("No se pudo subir el archivo: " + file.getOriginalFilename(), e);
        }
    }


    public ArchivoAdjuntoResponseDTO recuperarArchivoBase64(String nombreArchivo){
        try {
            ArchivoAdjuntoResponseDTO adjunto = new ArchivoAdjuntoResponseDTO();
            String archivoAdjunto = ftpService.downloadFileAsBase64(epsFtpPath, nombreArchivo);
            adjunto.setArchivoBase64(archivoAdjunto);
            return adjunto;
        } catch (IOException e) {
            throw new CuadrillaException("Error descargando imagen del FTP: " + nombreArchivo, e);
        }
    }

    public List<EpsDTO> obtenerEps() {
        return jpaEpsRepository.obtenerEps();
    }

    public EpsDTO buscarPorCodigo(String codigo) {
        return jpaEpsRepository.findByCodigo(codigo)
            .orElseThrow(() -> new EntityNotFoundException(Constantes.EPS_NO_ENCONTRADA_ID));
    }

    public Page<EpsDTO> obtenerEpsFiltro(EpsRequestDTO request){
        Pageable pageable = PageRequest.of(request.getPaginaActual() - 1, request.getItemsPorPagina());
        return jpaEpsRepository.obtenerEpsFiltrado(
            request.getCodigo(), 
            request.getNombre(), 
            request.getSiglas(), 
            request.getEsEliminado(),
            pageable
        );
    }

    public Integer actualizarDatosEps(EpsRequestDTO request) {

        // Obtenemos los datos actuales de la Eps
        EpsEntity epsValorAnterior = jpaEpsRepository.findById(request.getId())
            .orElseThrow(() -> new EntityNotFoundException(Constantes.EPS_NO_ENCONTRADA_ID));

        String valorAnterior = LogAuditoriaJson.extraerCamposComoJson(
            epsValorAnterior,
            campos
        );

        Integer columnasAfectadas = jpaEpsRepository.actualizarDatosEps(
            request.getId(),
            request.getNombre(),
            request.getCodigo(),
            request.getSiglas(),
            request.getLogo(),
            request.getLogoMini(),
            request.getImagen(),
            !request.getEsEliminado(),
            request.getUsuarioId(),
            request.getRepresentante(),
            request.getDireccionFiscal(),
            request.getDireccionComercial(),
            request.getTelefono(),
            request.getWebsite(),
            request.getEmail(),
            request.getPaleta()
        );

        // Obtenemos los datos nuevos de la Eps
        EpsEntity epsValorNuevo = new EpsEntity();
        epsValorNuevo.setId(request.getId());
        epsValorNuevo.setNombre(request.getNombre());
        epsValorNuevo.setCodigo(request.getCodigo());
        epsValorNuevo.setSigla(request.getSiglas());
        epsValorNuevo.setLogo(request.getLogo());
        epsValorNuevo.setLogoMini(request.getLogoMini());
        epsValorNuevo.setImagen(request.getImagen());
        epsValorNuevo.setEsEliminado(request.getEsEliminado());
        epsValorNuevo.setRepresentante(request.getRepresentante());
        epsValorNuevo.setDireccionFiscal(request.getDireccionFiscal());
        epsValorNuevo.setDireccionComercial(request.getDireccionComercial());
        epsValorNuevo.setTelefono(request.getTelefono());
        epsValorNuevo.setWebsite(request.getWebsite());
        epsValorNuevo.setEmail(request.getEmail());
        epsValorNuevo.setPaleta(request.getPaleta());

        String valorNuevo = LogAuditoriaJson.extraerCamposComoJson(
            epsValorNuevo,
            campos
        );

        logAuditoriaSeguridadService.registrarAuditoriaMaestroSeguridad(
            Constantes.MODULO_SEG_EMPRESAS, 
            Constantes.ACCION_SEG_ACTUALIZACION, 
            "Modificación de EPS: " + epsValorAnterior.getNombre(), 
            "", 
            valorNuevo,
            valorAnterior
        );

        return columnasAfectadas;
    }

    public Integer eliminarEps(EpsRequestDTO request){

        EpsEntity eps = jpaEpsRepository.findById(request.getId())
            .orElseThrow(() -> new EntityNotFoundException(Constantes.EPS_NO_ENCONTRADA_ID));

        Integer columnasAfectadas = jpaEpsRepository.eliminarEps(request.getId(), request.getUsuarioId());

        logAuditoriaSeguridadService.registrarAuditoriaMaestroSeguridad(
            Constantes.MODULO_SEG_EMPRESAS, 
            Constantes.ACCION_SEG_ELIMINACION, 
            "Eliminación de EPS: " + eps.getNombre(), 
            "", 
            "{\"esEliminado\": true}",
            "{\"esEliminado\": false}"
        );

        return columnasAfectadas;
    }

    public Integer yaExistemaEpsConNombre(EpsRequestDTO request){
        boolean existeCodigo = !jpaEpsRepository.existeEpsCodigo(request.getCodigo(), request.getId()).isEmpty();
        boolean existeNombre = !jpaEpsRepository.existsEps(request.getNombre(), request.getId()).isEmpty();

        Integer codigo = 200;
        if (existeNombre) {
            codigo = 201;
        } 
        else if (existeCodigo) {
            codigo = 202;
        }
        return codigo;
    }
}
