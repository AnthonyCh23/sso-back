package org.core.otass.application.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.core.otass.application.dto.RolPorUsuarioRequestDTO;
import org.core.otass.application.dto.RolPorUsuarioResponseDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.application.util.LogAuditoriaJson;
import org.core.otass.infrastructure.persistence.entity.RolEntity;
import org.core.otass.infrastructure.persistence.entity.UsuarioEntity;
import org.core.otass.infrastructure.persistence.entity.UsuarioRolEntity;
import org.core.otass.infrastructure.persistence.repository.JpaRolPorUsuarioRepository;
import org.core.otass.infrastructure.persistence.repository.JpaRolRepository;
import org.core.otass.infrastructure.persistence.repository.JpaUsuarioRepository;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RolPorUsuarioService {

    private final JpaRolRepository jpaRolRepository;
    private final JpaRolPorUsuarioRepository jpaRolPorUsuarioRepository;
    private final LogAuditoriaSeguridadService auditoriaService;
    private final JpaUsuarioRepository jpaUsuarioRepository;

    public List<RolPorUsuarioResponseDTO> obtenerRolesPorUsuario(Integer usuarioId, Integer sistemaId, Integer epsId) {
        return jpaRolPorUsuarioRepository.obtenerRolesPorUsuario(usuarioId, sistemaId, epsId);
    }

    public List<RolPorUsuarioResponseDTO> obtenerRolesPorUsuarioAsociados(Integer usuarioId, Integer sistemaId) {
        return jpaRolPorUsuarioRepository.obtenerRolesPorUsuarioAsociados(usuarioId, sistemaId);
    }

    public int asociarRolPorUsuario(List<RolPorUsuarioRequestDTO> requestList) {

        RolPorUsuarioRequestDTO primerRegistro = requestList.get(0);

        // Recuperamos el usuario
        UsuarioEntity usuario = jpaUsuarioRepository.findById(primerRegistro.getUsuarioId())
            .orElseThrow(() -> new EntityNotFoundException("No se encontro el usuario ID: " + primerRegistro.getUsuarioId()));

        // Campos a recuperar
        List<String> campos = List.of("id", "epsId", "nombre", "codigo", "descripcion");
        // Encontramos las asociaciones antiguas
        List<UsuarioRolEntity> lstAsociaciones = jpaRolPorUsuarioRepository.findByEpsIdAndSistemaIdAndUsuarioIdAndEsEliminadoFalse(
            primerRegistro.getEmpresaId(),
            primerRegistro.getSistemaId(),
            primerRegistro.getUsuarioId()
        ).orElse(List.of());

        // Si encontramos asociaciones
        List<RolEntity> rolesAnteriores = new ArrayList<>();
        if (!lstAsociaciones.isEmpty()) {
            for (UsuarioRolEntity entity : lstAsociaciones) {
                jpaRolRepository.findById(entity.getRolId()).ifPresent(rolesAnteriores::add);
            }
        }
        String valorAnterior = "";
        if (!rolesAnteriores.isEmpty()) {
            valorAnterior = LogAuditoriaJson.extraerListaCamposComoJson(rolesAnteriores, campos);
        }

        // Actualizamos las asociaciones anteriores
        jpaRolPorUsuarioRepository.actualizarEstadoAsociacionRolPorUsaurio(
            primerRegistro.getUsuarioId(),
            primerRegistro.getUsuarioRegId(), 
            primerRegistro.getSistemaId(),
            primerRegistro.getEmpresaId()
        );

        // Registramos las nuevas asociaciones
        String valorNuevo = "";
        if (Boolean.FALSE.equals(primerRegistro.getIsEmpty())) {
            List<UsuarioRolEntity> entidades = requestList.stream().map(request -> {
                UsuarioRolEntity rolPorUsuario = new UsuarioRolEntity();
                rolPorUsuario.setUsuarioId(request.getUsuarioId());
                rolPorUsuario.setRolId(request.getRolId());
                rolPorUsuario.setNActivo(request.getActivo());
                rolPorUsuario.setUsuarioRegistraId(request.getUsuarioRegId());
                rolPorUsuario.setUsuarioModificaId(request.getUsuarioRegId());
                rolPorUsuario.setFechaCreacion(LocalDateTime.now());
                rolPorUsuario.setFechaModificacion(LocalDateTime.now());
                rolPorUsuario.setSistemaId(request.getSistemaId());
                rolPorUsuario.setEpsId(request.getEmpresaId());
                rolPorUsuario.setEsEliminado(false);
                return rolPorUsuario;
            }).collect(Collectors.toList());

            // Guardamos los registros
            List<UsuarioRolEntity> nuevosRegistros = jpaRolPorUsuarioRepository.saveAll(entidades);

            List<RolEntity> nuevosRoles = new ArrayList<>();
            for (UsuarioRolEntity entity : nuevosRegistros) {
                jpaRolRepository.findById(entity.getRolId()).ifPresent(nuevosRoles::add);
            }
            valorNuevo = LogAuditoriaJson.extraerListaCamposComoJson(nuevosRoles, campos);
        }

        String mensajeExtra = (valorNuevo == null || valorNuevo.isEmpty())
            ? "No se asoció ningún rol al usuario: " + usuario.getNombreUsuario()
            : "";

        auditoriaService.registrarAuditoriaMaestroSeguridad(
            Constantes.MODULO_SEG_USUARIOS,
            Constantes.ACCION_SEG_CONFIGURACION,
            "Asociación de Roles al usuario: " + usuario.getNombreUsuario(),
            mensajeExtra,
            valorNuevo,
            valorAnterior
        );


        return 200;
    }

    public int actualizarRolActivoUsuario(List<RolPorUsuarioRequestDTO> rolList) {

        int contador = 0;

        for (int i = 0; i < rolList.size(); i++) {

            RolPorUsuarioRequestDTO rol = rolList.get(i);
            contador += jpaRolPorUsuarioRepository.actualizarRolActivoPorUsaurio(
                    rol.getUsuarioId(),
                    rol.getUsuarioRegId(),
                    rol.getRolId(),
                    rol.getSistemaId(),
                    rol.getActivo());
        }
        return contador;
    }
}
