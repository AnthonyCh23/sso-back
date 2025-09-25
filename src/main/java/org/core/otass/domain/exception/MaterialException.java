package org.core.otass.domain.exception;

public class MaterialException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    
    public MaterialException(String message) {
        super(message);
    }

    public MaterialException(String message, Throwable cause) {
        super(message, cause);
    }

    public MaterialException(Throwable cause) {
        super(cause);
    }

    public MaterialException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
    
}
