package org.core.otass.application.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.core.otass.domain.exception.LogAuditoriaException;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LogAuditoriaJson {

    private LogAuditoriaJson(){}

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static final String MSG_CAMPOS = "campos";
    private static final String MSG_OBJETO = "objeto";

    /* =========================
       API pública
       ========================= */

    public static <T> String extraerCamposComoJson(T objeto, List<String> campos) {
        validarNoNull(objeto, MSG_OBJETO);
        validarNoNull(campos, MSG_CAMPOS);

        Map<String, Object> fila = proyectarCampos(objeto, campos);
        return toJson(fila);
    }

    /** ↓↓↓ Método que querías simplificar ↓↓↓ */
    public static <T> String extraerListaCamposComoJson(List<T> objetos, List<String> campos) {
        validarNoNull(objetos, MSG_OBJETO);
        validarNoNull(campos,  MSG_CAMPOS);

        List<Map<String, Object>> resultado = new ArrayList<>(objetos.size());
        for (T obj : objetos) {
            resultado.add(proyectarCamposNullable(obj, campos));
        }
        return toJson(resultado);
    }

    public static List<String> detectarDiferencias(Map<String, Object> antes, Map<String, Object> despues) {
        if (antes == null || despues == null) return Collections.emptyList();

        List<String> modificados = new ArrayList<>();
        for (Map.Entry<String, Object> e : antes.entrySet()) {
            String k = e.getKey();
            if (!Objects.equals(e.getValue(), despues.get(k))) {
                modificados.add(k);
            }
        }
        return modificados;
    }

    public static String convertirAMapFiltradoJson(Map<String, Object> data, List<String> campos) {
        validarNoNull(data, "data");
        validarNoNull(campos, MSG_CAMPOS);

        Map<String, Object> filtrado = LinkedHashMap.newLinkedHashMap(campos.size());
        for (String c : campos) {
            filtrado.put(c, data.get(c));
        }
        return toJson(filtrado);
    }

    /* =========================
       Helpers
       ========================= */

    private static void validarNoNull(Object o, String nombre) {
        if (o == null) throw new IllegalArgumentException(nombre + " no pueden ser null");
    }

    /** Proyecta campos de un objeto no nulo (respeta orden de `campos`). */
    private static Map<String, Object> proyectarCampos(Object obj, List<String> campos) {
        Map<String, Object> fila = LinkedHashMap.newLinkedHashMap(campos.size());
        BeanWrapper wrapper = new BeanWrapperImpl(obj);
        for (String c : campos) fila.put(c, safeGet(wrapper, c));
        return fila;
    }

    /** Igual a proyectarCampos, pero si el objeto es null rellena con nulls. */
    private static Map<String, Object> proyectarCamposNullable(Object obj, List<String> campos) {
        if (obj == null) return filaNula(campos);
        return proyectarCampos(obj, campos);
    }

    private static Map<String, Object> filaNula(List<String> campos) {
        Map<String, Object> fila = LinkedHashMap.newLinkedHashMap(campos.size());
        for (String c : campos) fila.put(c, null);
        return fila;
    }

    /** Lee la propiedad con BeanWrapper; si no es legible o no existe, devuelve null. */
    private static Object safeGet(BeanWrapper wrapper, String property) {
        try {
            return wrapper.getPropertyValue(property);
        } catch (Exception ex) {
            // NotReadablePropertyException u otros: mejor debug que warn para no “spamear”
            log.debug("Propiedad '{}' no legible: {}", property, ex.getMessage());
            return null;
        }
    }

    private static String toJson(Object value) {
        try {
            return MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new LogAuditoriaException("Error al convertir a JSON", e);
        }
    }
}
