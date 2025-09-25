package org.core.otass.domain.exception;

public class LogAuditoriaException extends RuntimeException {

    public LogAuditoriaException(String message) {
        super(message);
    }

    public LogAuditoriaException(String message, Throwable cause) {
        super(message, cause);
    }
}