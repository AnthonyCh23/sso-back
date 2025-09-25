package org.core.otass.application.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.core.otass.application.dto.PerfilPorMenuRequestDTO;
import org.core.otass.application.dto.PerfilPorMenuResponseDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.application.util.LogAuditoriaJson;
import org.core.otass.infrastructure.persistence.entity.MenuEntity;
import org.core.otass.infrastructure.persistence.entity.MenuPorPerfilEntity;
import org.core.otass.infrastructure.persistence.entity.PerfilEntity;
import org.core.otass.infrastructure.persistence.repository.JpaMenuRepository;
import org.core.otass.infrastructure.persistence.repository.JpaPerfilPorMenuRepository;
import org.core.otass.infrastructure.persistence.repository.JpaPerfilRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PerfilPorMenuService {
    
    private final JpaPerfilRepository jpaPerfilRepository;
    private final JpaPerfilPorMenuRepository jpaPerfilPorMenuRepository;
    private final LogAuditoriaSeguridadService logAuditoriaSeguridadService;
    private final JpaMenuRepository jpaMenuRepository;

    public List<PerfilPorMenuResponseDTO> obtenerMenuPorPerfil(Integer perfilId, Integer sistemaId, Integer epsId) {
        return jpaPerfilPorMenuRepository.obtenerListaMenuPorPerfil(perfilId, sistemaId, epsId);
    }

    public int asociarMenuPorPerfil(List<PerfilPorMenuRequestDTO> requestList) {

        // Obtener el perfil
        PerfilEntity perfil = jpaPerfilRepository.findById(requestList.get(0).getPerfilId())
            .orElseThrow(() -> new IllegalArgumentException("Perfil no encontrado o eliminado"));

        // Asociaciones previas
        List<MenuPorPerfilEntity> previousEntities = jpaPerfilPorMenuRepository.findByPerfilIdAndSistemaIdAndEsEliminadoFalse(
            requestList.get(0).getPerfilId(), 
            requestList.get(0).getSistemaId()
        ).orElse(List.of());

        // Menus anteriores
        List<MenuEntity> previousMenus = new ArrayList<>();
        if (!previousEntities.isEmpty()) {
            for (MenuPorPerfilEntity entity : previousEntities) {
                jpaMenuRepository.findByIdAndEsEliminadoFalse(entity.getMenuId()).ifPresent(previousMenus::add);
            }
        }

        // Si no hay asociaciones previas, valorAnterior será una cadena vacía
        // Si hay asociaciones previas, se extraen los campos relevantes como JSON
        String valorAnterior = "";
        if (!previousMenus.isEmpty()) {
            valorAnterior = LogAuditoriaJson.extraerListaCamposComoJson(previousMenus, List.of("id", "nombre", "menuPadreId"));
        }

        // Actualizar estado de las asociaciones previas
        String valorNuevo = "";
        PerfilPorMenuRequestDTO firstRequest = requestList.get(0);
        jpaPerfilPorMenuRepository.actualizarEstadoAsociacionMenuPorPerfil(firstRequest.getPerfilId(), firstRequest.getSistemaId(), firstRequest.getUsuarioId());

        if (Boolean.FALSE.equals(firstRequest.getIsEmpty())){
            List<MenuPorPerfilEntity> entidades = requestList.stream().map(request -> {
                MenuPorPerfilEntity perfilPorMenu = new MenuPorPerfilEntity();
                perfilPorMenu.setPerfilId(request.getPerfilId());
                perfilPorMenu.setSistemaId(request.getSistemaId());
                perfilPorMenu.setMenuId(request.getMenuId());
                perfilPorMenu.setUsuarioReg(request.getUsuarioId());
                perfilPorMenu.setUsuarioMod(request.getUsuarioId());
                perfilPorMenu.setEsEliminado(false);
                perfilPorMenu.setFechaCreacion(LocalDateTime.now());
                perfilPorMenu.setFechaModificacion(LocalDateTime.now());
                return perfilPorMenu;

            }).collect(Collectors.toList());

            // Guardar las nuevas asociaciones
            List<MenuPorPerfilEntity> newEntities = jpaPerfilPorMenuRepository.saveAll(entidades);

            // Extraer los nuevos menús asociados
            List<MenuEntity> newMenus = new ArrayList<>();
            for (MenuPorPerfilEntity entity : newEntities) {
                jpaMenuRepository.findByIdAndEsEliminadoFalse(entity.getMenuId()).ifPresent(newMenus::add);
            }
            valorNuevo = LogAuditoriaJson.extraerListaCamposComoJson(newMenus, List.of("id", "nombre", "menuPadreId"));
        }

        logAuditoriaSeguridadService.registrarAuditoriaMaestroSeguridad(
            Constantes.MODULO_SEG_PERFILES, 
            Constantes.ACCION_SEG_CONFIGURACION, 
            "Asociación de menús al perfil: " + perfil.getNombre(), 
            valorNuevo.isEmpty() ? "No se asociaron Menús al perfil" : "", 
            valorNuevo, 
            valorAnterior
        );

        return 200;
    }
}
