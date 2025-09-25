package org.core.otass.domain.exception;

public class AlmacenException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AlmacenException(String message) {
        super(message);
    }

    public AlmacenException(String message, Throwable cause) {
        super(message, cause);
    }

    public AlmacenException(Throwable cause) {
        super(cause);
    }
    
    public AlmacenException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
    
}
