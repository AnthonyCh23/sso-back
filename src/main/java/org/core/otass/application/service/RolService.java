package org.core.otass.application.service;

import java.time.LocalDateTime;
import java.util.List;

import org.core.otass.application.dto.RolListadoDTO;
import org.core.otass.application.dto.RolRegistroDTO;
import org.core.otass.infrastructure.persistence.entity.RolEntity;
import org.core.otass.infrastructure.persistence.repository.JpaRolRepository;
import org.core.otass.application.util.Constantes;
import org.core.otass.application.util.LogAuditoriaJson;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor

public class RolService {

    private final JpaRolRepository jpaRolRepository;
    private final LogAuditoriaSeguridadService serviceAuditoria;

    List<String> columnas = List.of("id", "epsId", "nombre", "codigo", "descripcion", "sistemaId", "esEliminado");

    public List<RolListadoDTO> obtenerRolUsuario(Integer id) {
        return jpaRolRepository.obtenerRolUsuario(id);
    }

    public Page<RolListadoDTO> obtenerListaRolPorEmpresa(RolRegistroDTO request) {
        Pageable pageable = PageRequest.of(request.getPaginaActual() - 1, request.getItemsPorPagina());
        return jpaRolRepository.obtenerListaRolPorEmpresa(
            request.getEpsId(), 
            request.getSistemaId(), 
            request.getNombre(), 
            request.getEstado(),
            pageable
        );
    }

    public RolListadoDTO registrarRol(RolRegistroDTO request) {
        RolEntity rol = new RolEntity();

        rol.setNombre(request.getNombre());
        rol.setDescripcion(request.getDescripcion());
        rol.setCodigo(request.getCodigo());
        rol.setEsEliminado(false);
        rol.setEpsId(request.getEpsId());
        rol.setSistemaId(request.getSistemaId());
        rol.setUsuarioRegistraId(request.getUsuarioId());
        rol.setUsuarioModificaId(request.getUsuarioId());
        rol.setFechaCreacion(LocalDateTime.now());
        rol.setFechaModificacion(LocalDateTime.now());

        // Registramos en el log de auditoria seguridad
        RolEntity saved = jpaRolRepository.save(rol);
        String nuevoValor = LogAuditoriaJson.extraerCamposComoJson(saved, columnas);

        serviceAuditoria.registrarAuditoriaMaestroSeguridad(
            Constantes.MODULO_SEG_ROLES, 
            Constantes.ACCION_SEG_CREACION, 
            "Creación de Rol: " + saved.getNombre(), 
            "", 
            nuevoValor, 
            ""
        );

        return new RolListadoDTO(
                saved.getId(),
                saved.getNombre(),
                saved.getCodigo(),
                saved.getDescripcion(),
                saved.getEsEliminado(),
                saved.getEpsId(),
                saved.getSistemaId()
                );
    }

    public int editarRol(RolRegistroDTO request) {


        // Obtenemos el valor previo a la modificacion
        RolEntity rolValorAnterior = jpaRolRepository.findById(request.getId())
            .orElseThrow(() -> new EntityNotFoundException("Rol no encontrado"));
        String valorAnterior = LogAuditoriaJson.extraerCamposComoJson(rolValorAnterior, columnas);

        // Actualizamos los datos del Rol
        Integer lineasAfectadas = jpaRolRepository.editarRol(
            request.getId(),
            request.getNombre(),
            request.getCodigo(),
            request.getDescripcion(),
            request.getUsuarioId(),
            request.getEpsId(),
            !request.getEstado()
        );

        // Obtenemos los nuevos valores del rol
        RolEntity rolValorNuevo = new RolEntity();
        rolValorNuevo.setId(request.getId());
        rolValorNuevo.setNombre(request.getNombre());
        rolValorNuevo.setCodigo(request.getCodigo());
        rolValorNuevo.setDescripcion(request.getDescripcion());
        rolValorNuevo.setEsEliminado(!request.getEstado());
        rolValorNuevo.setEpsId(request.getEpsId());
        rolValorNuevo.setSistemaId(rolValorAnterior.getSistemaId());
        String valorNuevo = LogAuditoriaJson.extraerCamposComoJson(rolValorNuevo, columnas);

        // registramos los datos en el log de auditoria seguridad
        serviceAuditoria.registrarAuditoriaMaestroSeguridad(
            Constantes.MODULO_SEG_ROLES, 
            Constantes.ACCION_SEG_ACTUALIZACION, 
            "Modificación de Rol: " + rolValorNuevo.getNombre(), 
            "", 
            valorNuevo, 
            valorAnterior
        );

        return lineasAfectadas;
    }

    public int eliminarRol(RolRegistroDTO request) {

        // Obtenemos los datos del Rol
        
        RolEntity rol = jpaRolRepository.findById(request.getId())
            .orElseThrow(() -> new EntityNotFoundException("No se encontro el Rol"));
        String valorAnterior = LogAuditoriaJson.extraerCamposComoJson(rol, columnas);

        // Eliminamos el registro
        Integer lineasAfectadas = jpaRolRepository.eliminarRol(request.getId(), request.getUsuarioId());

        // registramos los datos en el log de auditoria seguridad
        serviceAuditoria.registrarAuditoriaMaestroSeguridad(
            Constantes.MODULO_SEG_ROLES, 
            Constantes.ACCION_SEG_ELIMINACION, 
            "Eliminación de Rol: " + rol.getNombre(), 
            "", 
            "", 
            valorAnterior
        );

        return lineasAfectadas;
    }

    public Boolean yaExistePerfilConNombre(RolRegistroDTO request){
        return !jpaRolRepository.existsRol(request.getEpsId(), request.getSistemaId(), request.getNombre(), request.getId()).isEmpty();   
    }
}
