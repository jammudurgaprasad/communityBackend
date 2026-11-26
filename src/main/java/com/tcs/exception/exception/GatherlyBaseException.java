package com.tcs.exception.exception;

public class GatherlyBaseException extends RuntimeException {
    public GatherlyBaseException(String message) {
        super(message);
    }

    public GatherlyBaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
