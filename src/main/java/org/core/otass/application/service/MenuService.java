package org.core.otass.application.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.core.otass.application.dto.MenuJerarquiaDTO;
import org.core.otass.application.dto.MenuListadoDTO;
import org.core.otass.application.dto.MenuRegistroDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.application.util.LogAuditoriaJson;
import org.core.otass.domain.exception.MenuException;
import org.core.otass.infrastructure.persistence.entity.MenuEntity;
import org.core.otass.infrastructure.persistence.repository.JpaMenuRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MenuService {

    private final LogAuditoriaSeguridadService auditoriaService;
    private final JpaMenuRepository menuRepository;

    public Page<MenuListadoDTO> obtenerMenusPorEmpresaYSistema(
        Integer epsId, 
        String grupo, 
        Integer orden,
        String nombre, 
        Integer sistemaId,
        Integer paginaActual,
        Integer itemsPorPagina
    ) {
        Integer menuPadreId = null;
        if (!"TODOS".equals(grupo)) {
            menuPadreId = Integer.parseInt(grupo);
        }

        Pageable pageable = PageRequest.of(paginaActual - 1, itemsPorPagina);
        return menuRepository.obtenerMenus(epsId, menuPadreId, orden, nombre, sistemaId, pageable);
    }

    public List<MenuListadoDTO> obtenerGruposPorEmpresaYSistema(Integer epsId, Integer sistemaId) {
        return menuRepository.obtenerGruposPorEmpresaYSistema(epsId, sistemaId);
    }

    public MenuListadoDTO registrarMenu(MenuRegistroDTO request) {
        try {
            MenuEntity menu = new MenuEntity();
            menu.setNombre(request.getNombre());
            menu.setIcono(request.getIcono());

            String grupoBase = "Nuevo Grupo";
            Integer menuPadreId;
            Integer nivel;
            String url = request.getUrl();
            Integer orden = request.getOrden();

            if (grupoBase.equals(request.getGrupo())) {
                menuPadreId = null;
                nivel = 1;

            } else {
                MenuEntity menuPadre = menuRepository.findById(Integer.parseInt(request.getGrupo()))
                        .orElseThrow(() -> new IllegalArgumentException("Grupo no encontrado"));
                menuPadre.setEsCabecera(true);
                menuRepository.save(menuPadre);
                nivel = menuPadre.getNivel() + 1;
                menuPadreId = menuPadre.getId();
            }

            menu.setEsCabecera(false);
            menu.setMenuPadreId(menuPadreId);
            menu.setNivel(nivel);
            menu.setUrl(url);
            menu.setOrden(orden);
            menu.setEpsId(request.getEpsId());
            menu.setSistemaId(request.getSistemaId());
            menu.setEsEliminado(false);
            menu.setFechaCreacion(LocalDateTime.now());
            menu.setFechaModificacion(LocalDateTime.now());
            MenuEntity saved = menuRepository.save(menu);

            // Obtenemos los valores del Menu
            String valorNuevo = LogAuditoriaJson.extraerCamposComoJson(saved, List.of("id", "epsId", "sistemaId", "menuPadreId", "nombre", "icono", "url"));

            // Registramos la creacion del menu en el log
            auditoriaService.registrarAuditoriaMaestroSeguridad(
                Constantes.MODULO_SEG_MENUS, 
                Constantes.ACCION_SEG_CREACION, 
                "Registro de Menú: " + saved.getNombre(), 
                "", 
                valorNuevo, 
                ""
            );

            return new MenuListadoDTO(
                    saved.getId(),
                    false,
                    saved.getNombre(),
                    saved.getIcono(),
                    saved.getUrl(),
                    saved.getMenuPadreId(),
                    "",
                    saved.getOrden(),
                    saved.getNivel(),
                    saved.getEsEliminado(),
                    saved.getEpsId());
        } catch (NumberFormatException e) {
            throw new MenuException(e.getMessage());
        }

    }

    public int editarMenu(MenuRegistroDTO request) {

        String grupoBase = "Nuevo Grupo";
        Integer menuPadreId;
        Integer nivel;
        String url = request.getUrl();

        // Campos a recuperar de MenuEntity
        List<String> campos = List.of("id", "epsId", "sistemaId", "menuPadreId", "nombre", "icono", "url");

        // Obtenemos los datos del menu antes de la actualizacion
        MenuEntity menuValorAnterior = menuRepository.findById(request.getMenuId())
            .orElseThrow(() -> new EntityNotFoundException("No se encontro en menu"));
        String valorAnterior = LogAuditoriaJson.extraerCamposComoJson(menuValorAnterior, campos);

        //Logica para registrar Menu
        if (grupoBase.equals(request.getGrupo())) {

            menuPadreId = null;
            nivel = 1;
        } else {

            MenuEntity menuPadre = menuRepository.findById(Integer.parseInt(request.getGrupo()))
                    .orElseThrow(() -> new IllegalArgumentException("Grupo no encontrado"));

            menuPadre.setEsCabecera(true);

            menuRepository.save(menuPadre);
            nivel = menuPadre.getNivel() + 1;
            menuPadreId = menuPadre.getId();
        }

        Integer updated = menuRepository.editarMenu(
                request.getMenuId(),
                request.getNombre(),
                request.getIcono(),
                url,
                menuPadreId,
                request.getOrden(),
                nivel,
                request.getEsCabecera());

        if (!Objects.equals(request.getMenuPadreIdOg(), menuPadreId) && request.getMenuPadreIdOg() != null) {
            MenuEntity padreAntiguo = menuRepository.findById(request.getMenuPadreIdOg())
                    .orElseThrow(() -> new IllegalArgumentException("Padre antiguo no encontrado"));

            List<MenuListadoDTO> subMenusPadre = menuRepository.obtenerSubmenus(padreAntiguo.getEpsId(), padreAntiguo.getSistemaId(), padreAntiguo.getId());

            if (subMenusPadre.isEmpty()) {
                padreAntiguo.setEsCabecera(false);
                menuRepository.save(padreAntiguo);
            }
        }

        // Obtenemos los nuevos datos del Menu
        MenuEntity menuValorNuevo = new MenuEntity();
        menuValorNuevo.setId(request.getMenuId());
        menuValorNuevo.setEpsId(menuValorAnterior.getEpsId());
        menuValorNuevo.setSistemaId(menuValorAnterior.getSistemaId());
        menuValorNuevo.setMenuPadreId(menuPadreId);
        menuValorNuevo.setNombre(request.getNombre());
        menuValorNuevo.setIcono(request.getIcono());
        menuValorNuevo.setUrl(url);
        String valorNuevo = LogAuditoriaJson.extraerCamposComoJson(menuValorNuevo, campos);

        // Registramos la creacion del menu en el log
        auditoriaService.registrarAuditoriaMaestroSeguridad(
            Constantes.MODULO_SEG_MENUS, 
            Constantes.ACCION_SEG_ACTUALIZACION, 
            "Modificación de Menú: " + menuValorNuevo.getNombre(), 
            "", 
            valorNuevo, 
            valorAnterior
        );

        return updated;
    }

    public int eliminarMenu(MenuRegistroDTO request) {
        return menuRepository.eliminarMenu(request.getMenuId());
    }

    public int eliminarEnCascada(MenuRegistroDTO request) {

        // Obtenemos los datos del Menu
        MenuEntity menu = menuRepository.findById(request.getMenuId())
            .orElseThrow(() -> new EntityNotFoundException("No se encontro el Menu"));

        // Logica para eliminar Menu
        List<MenuListadoDTO> subMenus = menuRepository.obtenerSubmenus(request.getEpsId(), request.getSistemaId(),
                request.getMenuId());

        if (request.getGrupo() != null) {

            Optional<MenuEntity> padre = menuRepository.findById(Integer.parseInt(request.getGrupo()));

            if (padre.isPresent()) {
                List<MenuListadoDTO> subMenusPadre = menuRepository.obtenerSubmenus(padre.get().getEpsId(), padre.get().getSistemaId(), padre.get().getId());
                
                if (subMenusPadre.size() == 1) {
                    padre.get().setEsCabecera(false);
                    MenuEntity menuSave = padre.get();
                    menuRepository.save(menuSave);
                }
            }
        }
        int count = 0;
        for (MenuListadoDTO subMenu : subMenus) {

            MenuRegistroDTO subRequest = new MenuRegistroDTO();
            subRequest.setMenuId(subMenu.getId());
            subRequest.setEpsId(request.getEpsId());
            subRequest.setSistemaId(request.getSistemaId());

            count += eliminarEnCascada(subRequest);
        }

        count += menuRepository.eliminarMenu(request.getMenuId());

        // Registramos la creacion del menu en el log
        auditoriaService.registrarAuditoriaMaestroSeguridad(
            Constantes.MODULO_SEG_MENUS, 
            Constantes.ACCION_SEG_ELIMINACION, 
            "Eliminación de Menú: " + menu.getNombre(), 
            "", 
            "{\"esEliminado\": \"true\"}",
            "{\"esEliminado\": \"false\"}"
        );

        return count;
    }

    public List<MenuJerarquiaDTO> obtenerListadoMenuJerarquico(Integer epsId, Integer sistemaId,Integer  usuarioId) {
        List<MenuListadoDTO> todoslosMenus = menuRepository
                .obtenerMenusPorEmpresaYSistemaporPerfil(epsId, sistemaId,usuarioId);

        if (todoslosMenus.isEmpty()) {
            return new ArrayList<>();
        }
        List<MenuJerarquiaDTO> listaMenuJerarquia = new ArrayList<>();
        Map<Integer, MenuJerarquiaDTO> mapaMenus = new HashMap<>();

        for (MenuListadoDTO menu : todoslosMenus) {

            MenuJerarquiaDTO menuJerarquia = new MenuJerarquiaDTO();
            menuJerarquia.setId(menu.getId());
            menuJerarquia.setNombre(menu.getNombre());
            menuJerarquia.setIcono(menu.getIcono());
            menuJerarquia.setUrl(menu.getUrl());
            menuJerarquia.setMenuPadreId(menu.getMenuPadreId());
            menuJerarquia.setOrden(menu.getOrden());
            menuJerarquia.setNivel(menu.getNivel());
            menuJerarquia.setEstado(menu.getEstado());
            menuJerarquia.setSubmenus(new ArrayList<>());
            mapaMenus.put(menu.getId(), menuJerarquia);
        }

        for (MenuJerarquiaDTO menu : mapaMenus.values()) {
            if (menu.getMenuPadreId() == null) {
                listaMenuJerarquia.add(menu);
            } else {
                MenuJerarquiaDTO padre = mapaMenus.get(menu.getMenuPadreId());
                if (padre != null) {
                    padre.getSubmenus().add(menu);
                } else {
                    listaMenuJerarquia.add(menu);
                }
            }
        }
        ordenarJerarquiaPorOrden(listaMenuJerarquia);
        return listaMenuJerarquia;
    }

    private void ordenarJerarquiaPorOrden(List<MenuJerarquiaDTO> lista) {
        if (lista == null)
            return;

        lista.sort(Comparator.comparing(MenuJerarquiaDTO::getOrden, Comparator.nullsLast(Integer::compareTo)));

        for (MenuJerarquiaDTO menu : lista) {
            ordenarJerarquiaPorOrden(menu.getSubmenus());
        }
    }
    
    public Boolean yaExistemaMenuConNombre(MenuRegistroDTO request){
        return !menuRepository.existsMenu(request.getEpsId(), request.getSistemaId(), request.getNombre(), request.getMenuId()).isEmpty();   
    }



}
