package org.core.otass.domain.exception;

public class AdjuntoOrdenTrabajoCuadrillaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AdjuntoOrdenTrabajoCuadrillaException(String message) {
        super(message);
    }

    public AdjuntoOrdenTrabajoCuadrillaException(String message, Throwable cause) {
        super(message, cause);
    }

    public AdjuntoOrdenTrabajoCuadrillaException(Throwable cause) {
        super(cause);
    }
    
}
