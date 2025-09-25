package org.core.otass.domain.exception;

public class FtpUploadException extends RuntimeException {
    public FtpUploadException(String message, Throwable cause) {
        super(message, cause);
    }
}
