package org.core.otass.domain.exception;

public class DispositivoMovilException extends RuntimeException {
    public DispositivoMovilException(String message) {
        super(message);
    }

    public DispositivoMovilException(String message, Throwable cause) {
        super(message, cause);
    }

    public DispositivoMovilException(Throwable cause) {
        super(cause);
    }
    
}
