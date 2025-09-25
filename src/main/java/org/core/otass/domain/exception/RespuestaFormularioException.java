package org.core.otass.domain.exception;

public class RespuestaFormularioException extends RuntimeException{
    
     public RespuestaFormularioException(String message) {
        super(message);
    }

    public RespuestaFormularioException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public RespuestaFormularioException(Throwable cause) {
        super(cause);
    }
}
