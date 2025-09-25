package org.core.otass.application.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.core.otass.application.dto.PerfilPorUsuarioDTO;
import org.core.otass.application.dto.PerfilPorUsuarioRequestDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.application.util.LogAuditoriaJson;
import org.core.otass.infrastructure.persistence.entity.PerfilEntity;
import org.core.otass.infrastructure.persistence.entity.UsuarioEntity;
import org.core.otass.infrastructure.persistence.entity.UsuarioPorPerfilEntity;
import org.core.otass.infrastructure.persistence.repository.JpaPerfilPorUsuarioRepository;
import org.core.otass.infrastructure.persistence.repository.JpaPerfilRepository;
import org.core.otass.infrastructure.persistence.repository.JpaUsuarioRepository;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PerfilPorUsuarioService {
    
    private final JpaPerfilPorUsuarioRepository jpaPerfilPorUsuarioRepository;
    private final LogAuditoriaSeguridadService auditoriaService;
    private final JpaPerfilRepository perfilRepository;
    private final JpaUsuarioRepository usuarioRepository;

    public List<PerfilPorUsuarioDTO> obtenerPerfilesPorUsuario(Integer usuarioId, Integer sistemaId, Integer epsId) {
        return jpaPerfilPorUsuarioRepository.obtenerListaPerfilPorUsuario(usuarioId, sistemaId, epsId);
    }

    public int asociarPerfilPorUsuario(PerfilPorUsuarioRequestDTO request) {

        // Campos a recuperar de Perfil
        List<String> campos = List.of("id", "nombre", "descripcion", "abreviatura");

        // Obtenemos el perfil nuevo o null en caso no lo tuviera
        PerfilEntity perfilNuevo = perfilRepository.findById(request.getPerfilId())
            .orElse(null);
        String valorNuevo = perfilNuevo != null ? LogAuditoriaJson.extraerCamposComoJson(perfilNuevo, campos) : "";

        // Obtenemos el Usuario
        UsuarioEntity usuario = usuarioRepository.findById(request.getUsuarioId())
            .orElseThrow(() -> new EntityNotFoundException("No se encontro el usuario ID: " + request.getUsuarioId()));

        // Obtenemos la asociacion anterior o null en caso no tenerla
        List<PerfilPorUsuarioDTO> listaAsociacionesAnteriores = jpaPerfilPorUsuarioRepository.obtenerAsociaciones(
            request.getEpsId(),
            request.getSistemaId(),
            request.getUsuarioId()
        );

        // Obtenemos el perfil anterior o null en caso no lo tuviera
        String valorAnterior = "";
        List<PerfilEntity> listaPerfilesAnteriores = new ArrayList<>();
        if (!listaAsociacionesAnteriores.isEmpty()) {
            for (PerfilPorUsuarioDTO entity : listaAsociacionesAnteriores) {
                perfilRepository.findById(entity.getId()).ifPresent(listaPerfilesAnteriores::add);
            }
            valorAnterior = LogAuditoriaJson.extraerListaCamposComoJson(listaPerfilesAnteriores, campos);
        }

        // Eliminamos las asociaciones anteriores
        jpaPerfilPorUsuarioRepository.actualizarAsociacionPerfilPorUsuario(
           request.getEpsId(),
           request.getUsuarioId(), 
           request.getUsuarioRegistroId(), 
           request.getSistemaId()
        );

        // Registramos la nueva asociacion en caso de haberla
        if (request.getPerfilId() != 0){
            UsuarioPorPerfilEntity usuarioPorPerfilEntity = new UsuarioPorPerfilEntity();
            usuarioPorPerfilEntity.setPerfilId(request.getPerfilId());
            usuarioPorPerfilEntity.setUsuarioId(request.getUsuarioId());
            usuarioPorPerfilEntity.setSistemaId(request.getSistemaId());
            usuarioPorPerfilEntity.setUsuarioRegistraId(request.getUsuarioRegistroId());
            usuarioPorPerfilEntity.setUsuarioModificaId(request.getUsuarioRegistroId());
            usuarioPorPerfilEntity.setEsEliminado(false);
            usuarioPorPerfilEntity.setFechaCreacion(LocalDateTime.now());
            usuarioPorPerfilEntity.setFechaModificacion(LocalDateTime.now());
            usuarioPorPerfilEntity.setEpsId(request.getEpsId());
            jpaPerfilPorUsuarioRepository.save(usuarioPorPerfilEntity);
        }

        // Registramos en el log de auditoria
        auditoriaService.registrarAuditoriaMaestroSeguridad(
            Constantes.MODULO_SEG_USUARIOS, 
            Constantes.ACCION_SEG_CONFIGURACION, 
            "Asociación de Perfil a usuario: " + usuario.getNombreUsuario(), 
            perfilNuevo != null ? "" : "No se asoció ningun perfil al usuario: " + usuario.getNombreUsuario(), 
            valorNuevo, 
            valorAnterior
        );
        
        return 200;
    }
}