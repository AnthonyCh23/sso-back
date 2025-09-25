package org.core.otass.domain.exception;

public class InventarioException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    
    public InventarioException(String message) {
        super(message);
    }

    public InventarioException(String message, Throwable cause) {
        super(message, cause);
    }

    public InventarioException(Throwable cause) {
        super(cause);
    }

    public InventarioException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
    
}
