package org.core.otass.domain.exception;

public class HistorialEventoOrdenTrabajoException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    
    public HistorialEventoOrdenTrabajoException(String message) {
        super(message);
    }

    public HistorialEventoOrdenTrabajoException(String message, Throwable cause) {
        super(message, cause);
    }

    public HistorialEventoOrdenTrabajoException(Throwable cause) {
        super(cause);
    }

    public HistorialEventoOrdenTrabajoException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
    
}
