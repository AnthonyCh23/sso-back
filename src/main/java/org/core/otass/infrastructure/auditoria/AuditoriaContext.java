package org.core.otass.infrastructure.auditoria;

import java.util.Optional;

import org.core.otass.infrastructure.persistence.entity.MaestroTipoEntity;

public class AuditoriaContext {

    private AuditoriaContext(){

    }

    private static final ThreadLocal<String> valorAnterior = new ThreadLocal<>();
    private static final ThreadLocal<String> valorNuevo = new ThreadLocal<>();
    private static final ThreadLocal<MaestroTipoEntity> moduloDinamico = new ThreadLocal<>();

    public static void setValores(String anterior, String nuevo) {
        valorAnterior.set(anterior);
        valorNuevo.set(nuevo);
    }

    public static void setModulo(MaestroTipoEntity modulo) {
        moduloDinamico.set(modulo);
    }

    public static Optional<MaestroTipoEntity> getModulo() {
        return Optional.ofNullable(moduloDinamico.get());
    }

    public static Optional<String> getValorAnterior() {
        return Optional.ofNullable(valorAnterior.get());
    }

    public static Optional<String> getValorNuevo() {
        return Optional.ofNullable(valorNuevo.get());
    }

    public static void clear() {
        valorAnterior.remove();
        valorNuevo.remove();
        moduloDinamico.remove();
    }
}
