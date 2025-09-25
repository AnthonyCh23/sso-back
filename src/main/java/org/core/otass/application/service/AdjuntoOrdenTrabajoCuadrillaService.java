package org.core.otass.application.service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.core.otass.application.dto.AdjuntoOrdenTrabajoCuadrillaResponseDTO;
import org.core.otass.application.dto.ArchivoAdjuntoResponseDTO;
import org.core.otass.application.dto.GuardarAdjuntosResultadoDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.domain.exception.AdjuntoOrdenTrabajoCuadrillaException;
import org.core.otass.infrastructure.persistence.entity.AdjuntoOrdenTrabajoCuadrillaEntity;
import org.core.otass.infrastructure.persistence.entity.CuadrillaOrdenEntity;
import org.core.otass.infrastructure.persistence.entity.OrdenTrabajoEntity;
import org.core.otass.infrastructure.persistence.repository.JpaAdjuntoOrdenTrabajoCuadrillaRepository;
import org.core.otass.infrastructure.persistence.repository.JpaCuadrillaRepository;
import org.core.otass.infrastructure.persistence.repository.JpaOrdenTrabajoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdjuntoOrdenTrabajoCuadrillaService {

    @Value("${ftp.orden.path}")
    private String ordenFtpPath;

    private final FtpService ftpService;
    private final JpaAdjuntoOrdenTrabajoCuadrillaRepository repository;
    private final JpaOrdenTrabajoRepository ordenTrabajoRepository;
    private final JpaCuadrillaRepository cuadrillaRepository;

    public GuardarAdjuntosResultadoDTO procesarAdjuntos(Integer ordenTrabajoId, Integer cuadrillaId, List<MultipartFile> imagenes) {
        OrdenTrabajoEntity orden = ordenTrabajoRepository.findById(ordenTrabajoId)
                .orElseThrow(() -> new AdjuntoOrdenTrabajoCuadrillaException("Orden de trabajo no encontrada"));

        CuadrillaOrdenEntity cuadrilla = cuadrillaRepository.findById(cuadrillaId)
                .orElseThrow(() -> new AdjuntoOrdenTrabajoCuadrillaException(Constantes.MENSAJE_CUADRILLA_NO_ENCONTRADA));

        if (imagenes == null || imagenes.isEmpty()) {
            log.warn("No se proporcionaron imágenes para adjuntar a la orden de trabajo {}", ordenTrabajoId);
            throw new AdjuntoOrdenTrabajoCuadrillaException("No se proporcionaron imágenes para adjuntar a la orden de trabajo");
        }
        return guardarAdjuntos(imagenes, orden, cuadrilla);
    }

    public GuardarAdjuntosResultadoDTO guardarAdjuntos(List<MultipartFile> archivos, OrdenTrabajoEntity orden, CuadrillaOrdenEntity cuadrilla) {
        int correlativo = repository.countByOrdenAndCuadrilla(orden.getId(), cuadrilla.getId()) + 1;

        int subidos = 0;
        List<String> omitidos = new ArrayList<>();

        for (MultipartFile archivo : archivos) {
            boolean debeProcesar = true;
            String originalFilename = archivo.getOriginalFilename();

            if (originalFilename == null || originalFilename.trim().isEmpty()) {
                omitidos.add("Archivo sin nombre");
                debeProcesar = false;
            } else if (repository.existsByOrdenTrabajoIdAndCuadrillaIdAndNombreOriginalArchivo(
                        orden.getId(), cuadrilla.getId(), originalFilename)) {
                omitidos.add(originalFilename);
                debeProcesar = false;
            }

            if (!debeProcesar) {
                continue; // Único continue permitido (opcionalmente puedes evitarlo también)
            }
            try {
                String extension = Objects.requireNonNull(originalFilename).substring(originalFilename.lastIndexOf('.') + 1);
                int year = LocalDateTime.now().getYear();

                String nombreFinal = String.format("%d%05d%04d.%s", year, orden.getId(), correlativo, extension);

                // Subir al FTP
                ftpService.uploadFile(ordenFtpPath, nombreFinal, archivo.getInputStream());

                // Guardar en BD
                AdjuntoOrdenTrabajoCuadrillaEntity entity = new AdjuntoOrdenTrabajoCuadrillaEntity();
                entity.setNombreOriginalArchivo(originalFilename);
                entity.setArchivo(nombreFinal);
                entity.setFormato(extension);
                entity.setFechaCreacion(LocalDateTime.now());
                entity.setOrdenTrabajo(orden);
                entity.setCuadrilla(cuadrilla);
                entity.setCorrelativo(correlativo);

                repository.save(entity);
                correlativo++;
                subidos++;

            } catch (IOException e) {
                // Si falló un archivo, continúa con el siguiente
                log.error("Error subiendo archivo '{}' al FTP", archivo.getOriginalFilename(), e);
                throw new AdjuntoOrdenTrabajoCuadrillaException("Error al subir archivo: " + archivo.getOriginalFilename(), e);
            }
        }

        return new GuardarAdjuntosResultadoDTO(subidos, omitidos.size(), omitidos);
    }

    public void eliminarAdjuntosPorId(Integer adjuntoOrdenCuadrillaId) {
        AdjuntoOrdenTrabajoCuadrillaEntity adjunto = repository.findById(adjuntoOrdenCuadrillaId)
                .orElseThrow(() -> new AdjuntoOrdenTrabajoCuadrillaException("Adjunto no encontrado"));
            ftpService.deleteFile(ordenFtpPath, adjunto.getArchivo());
            repository.delete(adjunto);
    }

    public AdjuntoOrdenTrabajoCuadrillaResponseDTO consultarExcelPorOrdenTrabajo(Integer ordenTrabajoId, Integer cuadrillaId) {
        AdjuntoOrdenTrabajoCuadrillaResponseDTO response = new AdjuntoOrdenTrabajoCuadrillaResponseDTO();
        response.setOrdenTrabajoId(ordenTrabajoId);
        response.setCuadrillaId(cuadrillaId);

        List<AdjuntoOrdenTrabajoCuadrillaEntity> adjuntos = repository.findByOrdenTrabajo_IdAndCuadrilla_IdAndEsFilePadronTrue(ordenTrabajoId, cuadrillaId);

        if (adjuntos.isEmpty()) {
            return response; // Retorna vacío si no hay adjuntos
        }

        List<ArchivoAdjuntoResponseDTO> archivosExcelBase64 = adjuntos.stream()
            .filter(adj -> {
                String formato = adj.getFormato();
                return formato != null && (formato.equalsIgnoreCase("xls") || formato.equalsIgnoreCase("xlsx"));
            })
            .map(adj -> {
                try {
                    ArchivoAdjuntoResponseDTO archivoAdjuntoDto = new ArchivoAdjuntoResponseDTO();
                    archivoAdjuntoDto.setNombreOriginalArchivo(adj.getNombreOriginalArchivo());
                    archivoAdjuntoDto.setId(adj.getId());
                    archivoAdjuntoDto.setNombreArchivo(adj.getArchivo());
                    String archivoAdjunto = ftpService.downloadFileAsBase64(ordenFtpPath, adj.getArchivo());
                    archivoAdjuntoDto.setArchivoBase64(archivoAdjunto);
                    return archivoAdjuntoDto;
                } catch (IOException e) {
                    log.error("Error descargando archivo '{}' del FTP", adj.getNombreOriginalArchivo(), e);
                    return null;
                }
            })
            .filter(Objects::nonNull)
            .toList();

        response.setArchivosAdjuntos(archivosExcelBase64.isEmpty() ? null : archivosExcelBase64);
        return response;
    }
    
    public AdjuntoOrdenTrabajoCuadrillaResponseDTO consultarAdjuntosPorOrdenTrabajo(Integer ordenTrabajoId, Integer cuadrillaId) {
        AdjuntoOrdenTrabajoCuadrillaResponseDTO response = new AdjuntoOrdenTrabajoCuadrillaResponseDTO();
        response.setOrdenTrabajoId(ordenTrabajoId);
        response.setCuadrillaId(cuadrillaId);
        List<AdjuntoOrdenTrabajoCuadrillaEntity> adjuntos = repository.findByOrdenTrabajo_IdAndCuadrilla_IdAndEsFilePadronFalse(ordenTrabajoId, cuadrillaId);
        if (adjuntos.isEmpty()) {
            return response; // Retorna vacío si no hay adjuntos
        }
        // Se retornan los datos adjuntos
        List<ArchivoAdjuntoResponseDTO> imagenesBase64 = adjuntos.stream()
            .map(adj -> {
                try {
                    ArchivoAdjuntoResponseDTO archivoAdjuntoDto = new ArchivoAdjuntoResponseDTO();
                    archivoAdjuntoDto.setNombreOriginalArchivo(adj.getNombreOriginalArchivo());
                    archivoAdjuntoDto.setId(adj.getId());
                    archivoAdjuntoDto.setNombreArchivo(adj.getArchivo());
                    String archivoAdjunto = ftpService.downloadFileAsBase64(ordenFtpPath, adj.getArchivo());
                    archivoAdjuntoDto.setArchivoBase64(archivoAdjunto);
                    return archivoAdjuntoDto;
                } catch (IOException e) {
                    // Puedes registrar el error o lanzar una excepción personalizada si lo prefieres
                    log.error("Error descargando archivo '{}' del FTP", adj.getNombreOriginalArchivo(), e);
                    return null; // Retorna null para filtrar más tarde
                }
            })
            .filter(Objects::nonNull) // Filtra los nulls en caso de errores de descarga
            .toList();
        response.setArchivosAdjuntos(imagenesBase64);
        if (imagenesBase64.isEmpty()) {
            response.setArchivosAdjuntos(null);
        }
        return response;
    }
}
