package org.core.otass.application.service;

import java.time.LocalDateTime;
import java.util.List;

import org.core.otass.application.util.Constantes;
import org.core.otass.application.util.LogAuditoriaJson;
import org.core.otass.application.dto.PerfilListadoDTO;
import org.core.otass.application.dto.PerfilRegistroRequestDTO;
import org.core.otass.infrastructure.persistence.entity.PerfilEntity;
import org.core.otass.infrastructure.persistence.repository.JpaPerfilRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PerfilService {

    private final JpaPerfilRepository jpaPerfilRepository;
    private final LogAuditoriaSeguridadService logAuditoriaSeguridadService;

    List<String> camposAuditoria = List.of("id", "nombre", "descripcion", "abreviatura", "sistemaId",
                "esEliminado");

    public Page<PerfilListadoDTO> listarPerfiles(PerfilRegistroRequestDTO request) {
        Pageable pageable = PageRequest.of(request.getPaginaActual() - 1, request.getItemsPorPagina());
        return jpaPerfilRepository.obtenerlistaPerfiles(
                request.getEpsId(),
                request.getSistema(),
                request.getNombre(),
                request.getEstado(),
                pageable);
    }

    public PerfilListadoDTO registrarPerfil(PerfilRegistroRequestDTO request) {

        PerfilEntity perfil = new PerfilEntity();
        perfil.setNombre(request.getNombre());
        perfil.setAbreviatura(request.getNemonico());
        perfil.setDescripcion(request.getDescripcion());
        perfil.setSistemaId(request.getSistema());
        perfil.setNUsuReg(request.getPerId());
        perfil.setNUsuMod(request.getPerId());
        perfil.setEsEliminado(false);
        perfil.setDFechaRegistro(LocalDateTime.now());
        perfil.setDFechaModificacion(LocalDateTime.now());
        perfil.setEpsId(request.getEpsId());

        PerfilEntity saved = jpaPerfilRepository.save(perfil);

        PerfilListadoDTO newPerfil = new PerfilListadoDTO(
                saved.getId(),
                saved.getNombre(),
                saved.getAbreviatura(),
                saved.getDescripcion(),
                saved.getSistemaId(),
                saved.getEsEliminado());

        // INICIO registrar auditoría de seguridad
        
        String valorNuevoJson = LogAuditoriaJson.extraerCamposComoJson(saved, camposAuditoria);

        logAuditoriaSeguridadService.registrarAuditoriaMaestroSeguridad(
                Constantes.MODULO_SEG_PERFILES,
                Constantes.ACCION_SEG_CREACION,
                "Creación de perfil: " + saved.getNombre(),
                "",
                valorNuevoJson,
                "");
        // FIN registrar auditoría de seguridad

        return newPerfil;
    }

    public int editarPerfil(PerfilRegistroRequestDTO request) {

        // Obtener valores actuales del perfil para registrar auditoría de seguridad
        PerfilEntity perfilValoresAnteriores = jpaPerfilRepository.findById(request.getId())
                .orElseThrow(() -> new IllegalArgumentException("Perfil no encontrado o eliminado"));

        String valorAnterior = LogAuditoriaJson.extraerCamposComoJson(perfilValoresAnteriores, camposAuditoria);

        // Editamos el perfil
        Integer filasActualizadas = jpaPerfilRepository.editarPerfil(
                request.getId(),
                request.getNombre(),
                request.getNemonico(),
                request.getDescripcion(),
                !request.getEstado(),
                request.getSistema(),
                request.getPerId());

        // Obtener valores nuevos del perfil para registrar auditoría de seguridad
        PerfilEntity perfilValoresNuevos = new PerfilEntity();
        perfilValoresNuevos.setId(request.getId());
        perfilValoresNuevos.setNombre(request.getNombre());
        perfilValoresNuevos.setAbreviatura(request.getNemonico());
        perfilValoresNuevos.setDescripcion(request.getDescripcion());
        perfilValoresNuevos.setEsEliminado(!request.getEstado());
        perfilValoresNuevos.setSistemaId(request.getSistema());

        String valorNuevo = LogAuditoriaJson.extraerCamposComoJson(perfilValoresNuevos, camposAuditoria);

        logAuditoriaSeguridadService.registrarAuditoriaMaestroSeguridad(
                Constantes.MODULO_SEG_PERFILES,
                Constantes.ACCION_SEG_ACTUALIZACION,
                "Modificación de perfil: " + perfilValoresNuevos.getNombre(),
                "",
                valorNuevo,
                valorAnterior);

        return filasActualizadas;
    }

    public int darBajaPerfil(PerfilRegistroRequestDTO request) {


        PerfilEntity perfilValoresAnteriores = jpaPerfilRepository.findById(request.getId())
                .orElseThrow(() -> new IllegalArgumentException("Perfil no encontrado o eliminado"));
        String valorAnterior = LogAuditoriaJson.extraerCamposComoJson(perfilValoresAnteriores, camposAuditoria);

        Integer filasActualizadas = jpaPerfilRepository.darBajaPerfil(
                request.getId(),
                request.getPerId());

        // Registrar auditoría de seguridad
        logAuditoriaSeguridadService.registrarAuditoriaMaestroSeguridad(
                Constantes.MODULO_SEG_PERFILES,
                Constantes.ACCION_SEG_ELIMINACION,
                "Eliminación del perfil: " + perfilValoresAnteriores.getNombre(),
                "Se dio de baja el perfil: " + perfilValoresAnteriores.getNombre(),
                "",
                valorAnterior);

        return filasActualizadas;
    }

    public Boolean yaExistePerfilConNombre(PerfilRegistroRequestDTO request) {
        return !jpaPerfilRepository.existsPerfil(request.getEpsId(), request.getSistema(), request.getNombre(), request.getId())
                .isEmpty();
    }
}