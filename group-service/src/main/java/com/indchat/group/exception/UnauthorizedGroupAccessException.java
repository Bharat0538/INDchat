package com.indchat.group.exception;

public class UnauthorizedGroupAccessException extends RuntimeException {
    public UnauthorizedGroupAccessException(String message) {
        super(message);
    }

    public UnauthorizedGroupAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
