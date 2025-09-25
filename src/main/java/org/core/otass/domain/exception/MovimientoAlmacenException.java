package org.core.otass.domain.exception;

public class MovimientoAlmacenException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    
    public MovimientoAlmacenException(String message) {
        super(message);
    }

    public MovimientoAlmacenException(String message, Throwable cause) {
        super(message, cause);
    }

    public MovimientoAlmacenException(Throwable cause) {
        super(cause);
    }

    public MovimientoAlmacenException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
    
}
