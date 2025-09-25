package org.core.otass.domain.exception;

public class UbicacionGpsException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public UbicacionGpsException(String message) {
        super(message);
    }

    public UbicacionGpsException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public UbicacionGpsException(Throwable cause) {
        super(cause);
    }
}
