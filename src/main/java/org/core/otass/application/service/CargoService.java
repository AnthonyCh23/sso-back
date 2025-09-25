package org.core.otass.application.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.core.otass.application.dto.CargoDTO;
import org.core.otass.application.dto.CargoMantenimientoDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.infrastructure.persistence.entity.CargoEntity;
import org.core.otass.infrastructure.persistence.entity.EpsEntity;
import org.core.otass.infrastructure.persistence.repository.JpaCargoRepository;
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
public class CargoService {

    private final JpaCargoRepository jpaCargoRepository;
    private final LogAuditoriaAccionesService auditoriaService;

    public List<CargoDTO> obtenerCargosPorEps(Integer epsId) {
        return jpaCargoRepository.obtenerCargosPorEps(epsId);
    }

    public List<CargoMantenimientoDTO> obtenerCargosMantenimientoPorEps(Integer epsId) {
        return jpaCargoRepository.obtenerCargosMantenimientoPorEps(epsId);
    }

    public String obtenerCodigoCargo(Integer epsId) {
        Integer codigo = jpaCargoRepository.obtenerCodigoCargo(epsId);
        return String.format("%04d", codigo);
    }

    public int verificarExistenciaCargo(Integer epsId, String nombre) {
        return jpaCargoRepository.verificarExistenciaCargo(epsId, nombre);
    }

    @Transactional
    public void registrarCargo(CargoMantenimientoDTO cargoDto) {
        CargoEntity entity = new CargoEntity();
        entity.setCodigo(cargoDto.getCodigo());
        entity.setCNombre(cargoDto.getNombre());
        entity.setCDescripcion(cargoDto.getDescripcion());
        entity.setNCostoHH(cargoDto.getCostohh());
        entity.setBEsEliminado(false);
        entity.setDFechaCreacion(LocalDateTime.now());
        entity.setDFechaModificacion(null);
        entity.setEps(new EpsEntity(cargoDto.getEpsId()));
        jpaCargoRepository.save(entity);
        auditoriaService.registrarAuditoriaConTipoMaestro(
            Constantes.MODULO_MANTENEDOR,
            Constantes.ACCION_CREACION,
            "Registro del cargo " + cargoDto.getNombre() + ".",
            "",
            "",
            ""
        );
    }

    @Transactional
    public void editarCargo(CargoMantenimientoDTO cargoDto) {
        CargoEntity entity = jpaCargoRepository.findById(cargoDto.getId())
            .orElseThrow(() -> new EntityNotFoundException("Cargo no encontrado con ID: " + cargoDto.getId()));
        Map<String, Object> estadoAnterior = generarValoresAuditoria(entity);
        entity.setCNombre(cargoDto.getNombre());
        entity.setCDescripcion(cargoDto.getDescripcion());
        entity.setNCostoHH(cargoDto.getCostohh());
        entity.setDFechaModificacion(LocalDateTime.now());
        Map<String, Object> estadoNuevo = generarValoresAuditoria(entity);
        List<String> camposModificados = detectarDiferencias(estadoAnterior, estadoNuevo);
        String valorAnteriorJson = convertirAMapFiltradoJson(estadoAnterior, camposModificados);
        String valorNuevoJson = convertirAMapFiltradoJson(estadoNuevo, camposModificados);
        jpaCargoRepository.save(entity);
        auditoriaService.registrarAuditoriaConTipoMaestro(
            Constantes.MODULO_MANTENEDOR,
            Constantes.ACCION_ACTUALIZACION,
            "Edición del cargo con código " + entity.getCodigo() + ".",
            "",
            valorNuevoJson,
            valorAnteriorJson
        );
    }

    @Transactional
    public void eliminarCargo(Integer id) {
        CargoEntity entity = jpaCargoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cargo no encontrado con ID: " + id));
        entity.setBEsEliminado(true);
        entity.setDFechaModificacion(LocalDateTime.now());
        jpaCargoRepository.save(entity);
        auditoriaService.registrarAuditoriaConTipoMaestro(
            Constantes.MODULO_MANTENEDOR,
            Constantes.ACCION_ELIMINACION,
            "Eliminación del cargo " + entity.getCNombre() + ".",
            "",
            "",
            ""
        );
    }

    private Map<String, Object> generarValoresAuditoria(CargoEntity entity) {
        Map<String, Object> valores = new LinkedHashMap<>();
        valores.put("nombreCargo", entity.getCNombre());
        valores.put("descripcionCargo", entity.getCDescripcion());
        valores.put("costoHoraCargo", entity.getNCostoHH());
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

