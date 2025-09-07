package com.indchat.presence.exception;

public class InvalidPresenceDataException extends RuntimeException {
    public InvalidPresenceDataException(String message) {
        super(message);
    }

    public InvalidPresenceDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
