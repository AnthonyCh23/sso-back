package org.core.otass.domain.exception;

public class FormularioExcepcion extends RuntimeException {

    public FormularioExcepcion(String message) {
        super(message);
    }

    public FormularioExcepcion(String message, Throwable cause) {
        super(message, cause);
    }

    public FormularioExcepcion(Throwable cause) {
        super(cause);
    }
    
}