package org.core.otass.domain.exception;

public class PersonalException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PersonalException(String message) {
        super(message);
    }

    public PersonalException(String message, Throwable cause) {
        super(message, cause);
    }

    public PersonalException(Throwable cause) {
        super(cause);
    }
    
}
