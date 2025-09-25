package org.core.otass.domain.exception;

public class CuadrillaException extends RuntimeException{

    public CuadrillaException(String message) {
        super(message);
    }

    public CuadrillaException(String message, Throwable cause) {
        super(message, cause);
    }
    
}
