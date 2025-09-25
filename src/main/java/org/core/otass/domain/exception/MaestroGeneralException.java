package org.core.otass.domain.exception;

public class MaestroGeneralException extends RuntimeException {

    public MaestroGeneralException(String message) {
        super(message);
    }

    public MaestroGeneralException(String message, Throwable cause) {
        super(message, cause);
    }
}