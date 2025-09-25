package org.core.otass.application.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.core.otass.application.dto.ColorDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.infrastructure.persistence.entity.ColorEntity;
import org.core.otass.infrastructure.persistence.entity.EpsEntity;
import org.core.otass.infrastructure.persistence.repository.JpaColorRepository;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ColorService {

    private final JpaColorRepository jpaColorRepository;
    private final LogAuditoriaAccionesService auditoriaService;

    public List<ColorDTO> obtenerColoresPorEps(Integer epsId) {
        return jpaColorRepository.obtenerListaColor(epsId);
    }

    public String obtenerCodigoColor(Integer epsId) {
        Integer codigo = jpaColorRepository.obtenerCodigoColor(epsId);
        return String.format("R%03d", codigo);
    }
    
    @Transactional
    public void registrarColor(ColorDTO colorDTO) {
        ColorEntity entity = new ColorEntity();
        entity.setNombre(colorDTO.getNombre());
        entity.setRgb(colorDTO.getRgb());
        entity.setCodigo(colorDTO.getCodigo());
        entity.setEsEliminado(false);
        entity.setFechaCreacion(LocalDateTime.now());
        entity.setFechaModificacion(null);
        entity.setEps(new EpsEntity(colorDTO.getEpsId()));
        jpaColorRepository.save(entity);
        auditoriaService.registrarAuditoriaConTipoMaestro(
            Constantes.MODULO_PARAMETRIZACION_COLORES,
            Constantes.ACCION_CREACION,
            "Registro del color " + colorDTO.getNombre() + ".",
            "",
            "",
            ""
        );
    }

    @Transactional
    public void editarColor(ColorDTO colorDTO) {
        ColorEntity entity = jpaColorRepository.findById(colorDTO.getColorId())
            .orElseThrow(() -> new EntityNotFoundException("Color no encontrado con ID: " + colorDTO.getColorId()));
        Map<String, Object> estadoAnterior = generarValoresAuditoria(entity);
        entity.setNombre(colorDTO.getNombre());
        entity.setRgb(colorDTO.getRgb());
        entity.setFechaModificacion(LocalDateTime.now());
        Map<String, Object> estadoNuevo = generarValoresAuditoria(entity);
        List<String> camposModificados = detectarDiferencias(estadoAnterior, estadoNuevo);
        String valorAnteriorJson = convertirAMapFiltradoJson(estadoAnterior, camposModificados);
        String valorNuevoJson = convertirAMapFiltradoJson(estadoNuevo, camposModificados);
        jpaColorRepository.save(entity);
        auditoriaService.registrarAuditoriaConTipoMaestro(
            Constantes.MODULO_PARAMETRIZACION_COLORES,
            Constantes.ACCION_ACTUALIZACION,
            "Edición del color con código " + entity.getCodigo() + ".",
            "",
            valorNuevoJson,
            valorAnteriorJson
        );
    }

    @Transactional
    public void eliminarColor(Integer id) {
        ColorEntity entity = jpaColorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Color no encontrado con ID: " + id));
        entity.setEsEliminado(true);
        entity.setFechaModificacion(LocalDateTime.now());
        jpaColorRepository.save(entity);
        auditoriaService.registrarAuditoriaConTipoMaestro(
            Constantes.MODULO_PARAMETRIZACION_COLORES,
            Constantes.ACCION_ELIMINACION,
            "Eliminación del color " + entity.getNombre() + ".",
            "",
            "",
            ""
        );
    }

    private Map<String, Object> generarValoresAuditoria(ColorEntity entity) {
        Map<String, Object> valores = new LinkedHashMap<>();
        valores.put("nombreColor", entity.getNombre());
        valores.put("rgbColor", entity.getRgb());
        valores.put("codigoColor", entity.getCodigo());
        return valores;
    }

    private List<String> detectarDiferencias(Map<String, Object> antes, Map<String, Object> despues) {
        List<String> modificados = new ArrayList<>();
        for (Map.Entry<String, Object> entry : antes.entrySet()) {
            String clave = entry.getKey();
            Object valAntes = entry.getValue();
            Object valDespues = despues.get(clave);
            if (!Objects.equals(valAntes, valDespues)) {
                modificados.add(clave);
            }
        }
        return modificados;
    }

    private String convertirAMapFiltradoJson(Map<String, Object> data, List<String> campos) {
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> filtrado = new LinkedHashMap<>();
        for (String campo : campos) {
            filtrado.put(campo, data.get(campo));
        }
        try {
            return mapper.writeValueAsString(filtrado);
        } catch (JsonProcessingException e) {
            log.error("Error al serializar JSON de auditoría: {}", e.getMessage(), e);
            return "{}";
        }
    }
}
