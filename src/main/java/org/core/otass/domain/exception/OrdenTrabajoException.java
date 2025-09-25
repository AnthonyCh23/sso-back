package org.core.otass.domain.exception;

public class OrdenTrabajoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public OrdenTrabajoException(String message) {
        super(message);
    }

    public OrdenTrabajoException(String message, Throwable cause) {
        super(message, cause);
    }

    public OrdenTrabajoException(Throwable cause) {
        super(cause);
    }

    public OrdenTrabajoException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
    
}
