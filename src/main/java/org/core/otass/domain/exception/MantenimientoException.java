package org.core.otass.domain.exception;

public class MantenimientoException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public MantenimientoException(String message) {
        super(message);
    }

    public MantenimientoException(String message, Throwable cause) {
        super(message, cause);
    }

    public MantenimientoException(Throwable cause) {
        super(cause);
    }
    
}
