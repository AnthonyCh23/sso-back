package org.core.otass.infrastructure.helper;

import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.util.Map;
import java.util.Objects;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AuditoriaHelper {

    private static final ObjectMapper mapper = new ObjectMapper();

    private AuditoriaHelper(){

    }

    public static String construirValorAnterior(Object original, Object actualizado) {
        return construirCambios(original, actualizado, true);
    }

    public static String construirValorNuevo(Object original, Object actualizado) {
        return construirCambios(original, actualizado, false);
    }

    private static String construirCambios(Object original, Object actualizado, boolean esAnterior) {
        Objects.requireNonNull(original, "original no puede ser null");
        Objects.requireNonNull(actualizado, "actualizado no puede ser null");

        if (!original.getClass().equals(actualizado.getClass())) {
            log.warn("Clases diferentes: {} vs {}", original.getClass(), actualizado.getClass());
            return null;
        }

        StringBuilder sb = new StringBuilder();

        try {
            for (PropertyDescriptor pd :
                    Introspector.getBeanInfo(original.getClass(), Object.class).getPropertyDescriptors()) {

                var getter = pd.getReadMethod();
                if (getter != null) {  // evitamos continue
                    Object v1 = getter.invoke(original);
                    Object v2 = getter.invoke(actualizado);

                    if (!Objects.equals(v1, v2)) {
                        Object valor = esAnterior ? v1 : v2;
                        sb.append(pd.getName())
                        .append("=")
                        .append(formatearValor(valor))
                        .append(", ");
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Error leyendo propiedades: {}", e.getMessage());
        }

        return !sb.isEmpty() ? sb.substring(0, sb.length() - 2) : null;
    }

    private static String formatearValor(Object valor) {
        if (valor == null) return "null";
        try {
            return switch (valor) {
                case String s          -> s;
                case Number n          -> n.toString();
                case Boolean b         -> b.toString();
                case Iterable<?> i     -> mapper.writeValueAsString(i).replace("\"", "'");
                case Map<?, ?> m       -> mapper.writeValueAsString(m).replace("\"", "'");
                default                -> mapper.writeValueAsString(valor).replace("\"", "'");
            };
        } catch (JsonProcessingException e) {
            log.warn("Error formateando valor: {}", e.getMessage());
            return valor.toString();
        }
    }

}
