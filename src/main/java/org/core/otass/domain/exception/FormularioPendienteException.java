package org.core.otass.domain.exception;

import java.util.List;

public class FormularioPendienteException extends RuntimeException {

    private final List<String> ordenesPendientes;

    public FormularioPendienteException(String mensaje, List<String> ordenesPendientes) {
        super(mensaje);
        this.ordenesPendientes = ordenesPendientes;
    }

    public List<String> getOrdenesPendientes() {
        return ordenesPendientes;
    }

}
