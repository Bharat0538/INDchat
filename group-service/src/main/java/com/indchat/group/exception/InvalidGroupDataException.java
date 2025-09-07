package com.indchat.group.exception;

public class InvalidGroupDataException extends RuntimeException {
    public InvalidGroupDataException(String message) {
        super(message);
    }

    public InvalidGroupDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
