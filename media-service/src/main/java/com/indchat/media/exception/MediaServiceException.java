package com.indchat.media.exception;

public class MediaServiceException extends RuntimeException {
    public MediaServiceException(String message, Throwable cause) {
        super(message, cause);
    }

    public MediaServiceException(String message) {
        super(message);
    }
}
