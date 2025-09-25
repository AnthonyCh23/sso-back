package org.core.otass.application.service;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;

import org.core.otass.application.dto.ArchivoAdjuntoResponseDTO;

import org.core.otass.domain.exception.CuadrillaException;
import org.core.otass.infrastructure.persistence.entity.UsuarioEntity;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FotoPerfiService {

    @Value("${ftp.eps.path}")
    private String uploadPath;

    private final FtpService ftpService;
    private final UsuarioService usuarioService;

    public String guardarImagen(MultipartFile file, Integer personaId) {
        try {
            String nombreOriginal = file.getOriginalFilename();
            String nombreUnico = UUID.randomUUID() + "-" + nombreOriginal;

            Optional<UsuarioEntity> usuarioOptional = usuarioService.obtenerUsuarioPorEpsIdActivo(personaId);
            if (usuarioOptional.isPresent()) {
                UsuarioEntity usuario = usuarioOptional.get();
                usuario.setFotoPerfil(nombreUnico);
                usuarioService.grabarEntidad(usuario);
            }
            ftpService.uploadFile(uploadPath, nombreUnico, file.getInputStream());
            return nombreUnico;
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
}
